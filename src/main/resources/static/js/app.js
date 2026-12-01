/* 校园失物招领平台 - 轻量交互脚本
   仅做渐进增强：提示自动淡出、表单提交保护、必填校验反馈。 */
(function () {
    "use strict";

    document.addEventListener("DOMContentLoaded", function () {

        /* 1. 操作成功提示 3.2 秒后自动淡出 */
        document.querySelectorAll(".alert-success").forEach(function (el) {
            setTimeout(function () {
                el.style.transition = "opacity .5s ease, transform .5s ease";
                el.style.opacity = "0";
                el.style.transform = "translateY(-6px)";
                setTimeout(function () { el.remove(); }, 520);
            }, 3200);
        });

        /* 2. 表单重复提交保护 */
        document.querySelectorAll("form").forEach(function (form) {
            form.addEventListener("submit", function () {
                var btn = form.querySelector('button[type="submit"]');
                if (!btn || btn.disabled) {
                    return;
                }
                if (form.dataset.confirmSkip === "1") {
                    return;
                }
                setTimeout(function () {
                    btn.disabled = true;
                    btn.style.opacity = ".7";
                    btn.style.cursor = "not-allowed";
                    var label = btn.querySelector("span");
                    if (label && label.textContent.trim().length > 0) {
                        label.textContent = "处理中…";
                    }
                }, 30);
            });
        });

        /* 3. 手机号输入框只保留数字 */
        var phone = document.querySelector("#contactPhone");
        if (phone) {
            phone.addEventListener("input", function () {
                this.value = this.value.replace(/\D/g, "").slice(0, 11);
            });
        }

        /* 4. 按 Esc 关闭提示条 */
        document.addEventListener("keydown", function (e) {
            if (e.key === "Escape") {
                document.querySelectorAll(".alert").forEach(function (el) { el.remove(); });
            }
        });

        /* 5. 表单里的内置图库：点击缩略图把地址填进图片输入框 */
        var pickers = document.querySelectorAll("[data-pick-img]");
        if (pickers.length) {
            pickers.forEach(function (btn) {
                btn.addEventListener("click", function () {
                    var input = document.getElementById("imageUrl");
                    if (!input) {
                        return;
                    }
                    input.value = btn.getAttribute("data-pick-img");
                    input.dispatchEvent(new Event("input", { bubbles: true }));
                    pickers.forEach(function (other) { other.classList.remove("active"); });
                    btn.classList.add("active");
                });
            });
        }
    });
})();
