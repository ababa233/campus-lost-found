/**
 * 登录后截图：node shot-auth.cjs <user> <pass> <targetUrl> <outPath> [waitMs]
 * 通过 CDP 调用 /api/auth/login 获取 JWT，写入 localStorage 后访问目标页面。
 */
const { spawn } = require("child_process");
const fs = require("fs");
const http = require("http");
const path = require("path");

const CHROME = "C:/Program Files/Google/Chrome/Application/chrome.exe";
const username = process.argv[2];
const password = process.argv[3];
const targetUrl = process.argv[4];
const outPath = process.argv[5];
const waitMs = Number(process.argv[6] || 4500);
const port = 9400 + Math.floor(Math.random() * 200);
const profile = path.join("D:/deepseek工作区/tools/tmp", "cdp-" + Date.now());

const chrome = spawn(CHROME, [
  "--headless=new", "--no-sandbox", "--disable-gpu", "--hide-scrollbars",
  "--disable-dev-shm-usage", "--remote-debugging-port=" + port,
  "--user-data-dir=" + profile, "--window-size=1440,1150", "about:blank"
], { stdio: "ignore" });

function getJson(pathname) {
  return new Promise((resolve, reject) => {
    const req = http.get({ host: "127.0.0.1", port, path: pathname }, (res) => {
      let data = "";
      res.on("data", (c) => (data += c));
      res.on("end", () => { try { resolve(JSON.parse(data)); } catch (e) { reject(e); } });
    });
    req.on("error", reject);
    req.setTimeout(4000, () => req.destroy(new Error("timeout")));
  });
}

async function waitForVersion(retries = 40) {
  for (let i = 0; i < retries; i++) {
    try { return await getJson("/json/version"); } catch (e) { await new Promise((r) => setTimeout(r, 250)); }
  }
  throw new Error("chrome 未就绪");
}

async function main() {
  await waitForVersion();
  const list = await getJson("/json/list");
  const page = list.find((t) => t.type === "page");
  if (!page) throw new Error("没有 page target");
  const ws = new WebSocket(page.webSocketDebuggerUrl);
  await new Promise((resolve, reject) => { ws.onopen = resolve; ws.onerror = () => reject(new Error("ws error")); });
  let nextId = 1;
  const pending = new Map();
  ws.onmessage = (ev) => {
    const msg = JSON.parse(ev.data);
    if (msg.id && pending.has(msg.id)) { pending.get(msg.id)(msg.result || {}); pending.delete(msg.id); }
  };
  const call = (method, params = {}) => new Promise((resolve) => {
    const id = nextId++;
    pending.set(id, resolve);
    ws.send(JSON.stringify({ id, method, params }));
  });

  await call("Page.enable");
  await call("Runtime.enable");
  await call("Emulation.setDeviceMetricsOverride", { width: 1440, height: 1150, deviceScaleFactor: 1, mobile: false });
  await call("Page.navigate", { url: "http://127.0.0.1:5173/login" });
  await new Promise((r) => setTimeout(r, 1800));

  const loginExpr = `fetch('/api/auth/login', {method:'POST', headers:{'Content-Type':'application/json'}, body: JSON.stringify(${JSON.stringify({ username, password })})}).then(r => r.json()).then(d => { if (!d.token) throw new Error(d.message || 'login failed'); localStorage.setItem('clf_token', d.token); localStorage.setItem('clf_user', JSON.stringify(d.user)); return d.user.username; })`;
  const loginResult = await call("Runtime.evaluate", { expression: loginExpr, awaitPromise: true, returnByValue: true });
  if (loginResult.exceptionDetails) throw new Error("login failed: " + JSON.stringify(loginResult.exceptionDetails));

  await call("Page.navigate", { url: targetUrl });
  await new Promise((r) => setTimeout(r, waitMs));

  const shot = await call("Page.captureScreenshot", { format: "png", captureBeyondViewport: false });
  if (!shot || !shot.data) throw new Error("截图数据为空");
  fs.mkdirSync(path.dirname(outPath), { recursive: true });
  fs.writeFileSync(outPath, Buffer.from(shot.data, "base64"));
  console.log("saved:", outPath, fs.statSync(outPath).size, "bytes");
  ws.close();
}

main().then(() => { chrome.kill(); process.exit(0); })
  .catch((err) => { console.error("failed:", err.message); chrome.kill(); process.exit(1); });
