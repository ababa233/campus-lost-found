# -*- coding: utf-8 -*-
"""生成《校园失物招领平台》期中实验报告 DOCX。"""

import os

from docx import Document
from docx.enum.table import WD_TABLE_ALIGNMENT
from docx.enum.text import WD_ALIGN_PARAGRAPH
from docx.oxml import OxmlElement
from docx.oxml.ns import qn
from docx.shared import Cm, Pt, RGBColor

BASE = r"D:\deepseek工作区\campus-lost-found"
SHOTS = os.path.join(BASE, "docs", "shots")
OUT = os.path.join(BASE, "docs", "校园失物招领平台-期中实验报告.docx")

BRAND = RGBColor(0x12, 0x3A, 0x8A)
INK = RGBColor(0x0F, 0x17, 0x2A)
MUTED = RGBColor(0x55, 0x60, 0x74)


# --------------------------------------------------------------------------
# 基础工具
# --------------------------------------------------------------------------
def set_cn_font(run, ascii_font="Times New Roman", cn_font="宋体", size=None, bold=None, color=None):
    run.font.name = ascii_font
    run._element.rPr.rFonts.set(qn("w:eastAsia"), cn_font)
    if size is not None:
        run.font.size = Pt(size)
    if bold is not None:
        run.font.bold = bold
    if color is not None:
        run.font.color.rgb = color


def shade(element, hex_color):
    shd = OxmlElement("w:shd")
    shd.set(qn("w:val"), "clear")
    shd.set(qn("w:color"), "auto")
    shd.set(qn("w:fill"), hex_color)
    element.append(shd)


def para_shading(paragraph, hex_color):
    shade(paragraph._p.get_or_add_pPr(), hex_color)


def para_border(paragraph, color="D8DEE9"):
    pPr = paragraph._p.get_or_add_pPr()
    borders = OxmlElement("w:pBdr")
    for edge in ("top", "left", "bottom", "right"):
        el = OxmlElement(f"w:{edge}")
        el.set(qn("w:val"), "single")
        el.set(qn("w:sz"), "4")
        el.set(qn("w:space"), "4")
        el.set(qn("w:color"), color)
        borders.append(el)
    pPr.append(borders)


def add_page_number(paragraph):
    run = paragraph.add_run()
    begin = OxmlElement("w:fldChar")
    begin.set(qn("w:fldCharType"), "begin")
    instr = OxmlElement("w:instrText")
    instr.set(qn("xml:space"), "preserve")
    instr.text = " PAGE "
    end = OxmlElement("w:fldChar")
    end.set(qn("w:fldCharType"), "end")
    run._r.append(begin)
    run._r.append(instr)
    run._r.append(end)
    set_cn_font(run, size=9, color=MUTED)


def body(doc, text, size=10.5, bold=False, space_after=4, indent_first=True, align=None, color=None):
    p = doc.add_paragraph()
    pf = p.paragraph_format
    pf.space_before = Pt(0)
    pf.space_after = Pt(space_after)
    pf.line_spacing = 1.45
    if indent_first:
        pf.first_line_indent = Pt(size * 2)
    if align is not None:
        p.alignment = align
    run = p.add_run(text)
    set_cn_font(run, size=size, bold=bold, color=color)
    return p


def bullet(doc, text, size=10.5):
    p = doc.add_paragraph(style="List Bullet")
    p.paragraph_format.space_after = Pt(2)
    p.paragraph_format.line_spacing = 1.35
    run = p.add_run(text)
    set_cn_font(run, size=size)
    return p


def numbered(doc, index, text, size=10.5):
    p = doc.add_paragraph()
    pf = p.paragraph_format
    pf.left_indent = Cm(0.95)
    pf.first_line_indent = Cm(-0.95)
    pf.space_before = Pt(0)
    pf.space_after = Pt(3)
    pf.line_spacing = 1.4
    r_num = p.add_run(f"{index}. ")
    set_cn_font(r_num, size=size, bold=True, color=BRAND)
    r_text = p.add_run(text)
    set_cn_font(r_text, size=size)
    return p


def h1(doc, text):
    p = doc.add_heading(level=1)
    p.paragraph_format.space_before = Pt(16)
    p.paragraph_format.space_after = Pt(8)
    run = p.add_run(text)
    set_cn_font(run, ascii_font="Arial", cn_font="黑体", size=15, bold=True, color=BRAND)
    pPr = p._p.get_or_add_pPr()
    borders = OxmlElement("w:pBdr")
    bottom = OxmlElement("w:bottom")
    bottom.set(qn("w:val"), "single")
    bottom.set(qn("w:sz"), "8")
    bottom.set(qn("w:space"), "3")
    bottom.set(qn("w:color"), "123A8A")
    borders.append(bottom)
    pPr.append(borders)
    return p


def h2(doc, text):
    p = doc.add_heading(level=2)
    p.paragraph_format.space_before = Pt(10)
    p.paragraph_format.space_after = Pt(5)
    run = p.add_run(text)
    set_cn_font(run, ascii_font="Arial", cn_font="黑体", size=12, bold=True, color=INK)
    return p


def h3(doc, text):
    p = doc.add_heading(level=3)
    p.paragraph_format.space_before = Pt(8)
    p.paragraph_format.space_after = Pt(4)
    run = p.add_run(text)
    set_cn_font(run, ascii_font="Arial", cn_font="黑体", size=11, bold=True, color=INK)
    return p


def code_block(doc, text, size=8.5):
    p = doc.add_paragraph()
    pf = p.paragraph_format
    pf.space_before = Pt(4)
    pf.space_after = Pt(8)
    pf.left_indent = Cm(0.3)
    pf.line_spacing = 1.15
    pf.keep_together = True
    para_shading(p, "F5F7FA")
    para_border(p, "E3E8EF")
    lines = text.strip("\n").split("\n")
    for idx, line in enumerate(lines):
        run = p.add_run(line)
        run.font.name = "Consolas"
        run._element.rPr.rFonts.set(qn("w:eastAsia"), "微软雅黑")
        run.font.size = Pt(size)
        run.font.color.rgb = RGBColor(0x1F, 0x2A, 0x37)
        if idx < len(lines) - 1:
            run.add_break()
    return p


def caption(doc, text):
    p = doc.add_paragraph()
    p.alignment = WD_ALIGN_PARAGRAPH.CENTER
    p.paragraph_format.space_before = Pt(2)
    p.paragraph_format.space_after = Pt(10)
    run = p.add_run(text)
    set_cn_font(run, size=9, color=MUTED)
    return p


def set_col_widths(table, widths_cm):
    table.autofit = False
    tbl = table._tbl
    grid = tbl.find(qn("w:tblGrid"))
    if grid is not None:
        for idx, gridCol in enumerate(grid.findall(qn("w:gridCol"))):
            if idx < len(widths_cm):
                gridCol.set(qn("w:w"), str(int(widths_cm[idx] * 567)))
    for row in table.rows:
        for idx, width in enumerate(widths_cm):
            row.cells[idx].width = Cm(width)


def make_table(doc, headers, rows, widths, header_fill="E8F0FE", font_size=9.5):
    table = doc.add_table(rows=1, cols=len(headers))
    table.style = "Table Grid"
    table.alignment = WD_TABLE_ALIGNMENT.CENTER
    hdr = table.rows[0]
    for i, text in enumerate(headers):
        cell = hdr.cells[i]
        cell.text = ""
        p = cell.paragraphs[0]
        p.alignment = WD_ALIGN_PARAGRAPH.CENTER
        p.paragraph_format.space_before = Pt(2)
        p.paragraph_format.space_after = Pt(2)
        run = p.add_run(text)
        set_cn_font(run, ascii_font="Arial", cn_font="黑体", size=font_size, bold=True, color=BRAND)
        shade(cell._tc.get_or_add_tcPr(), header_fill)

    for row_data in rows:
        cells = table.add_row().cells
        for i, text in enumerate(row_data):
            p = cells[i].paragraphs[0]
            p.paragraph_format.space_before = Pt(1)
            p.paragraph_format.space_after = Pt(1)
            p.paragraph_format.line_spacing = 1.25
            if i == 0 and len(text) <= 6:
                p.alignment = WD_ALIGN_PARAGRAPH.CENTER
            run = p.add_run(str(text))
            set_cn_font(run, size=font_size)
    set_col_widths(table, widths)

    header_trPr = table.rows[0]._tr.get_or_add_trPr()
    tbl_header = OxmlElement("w:tblHeader")
    tbl_header.set(qn("w:val"), "true")
    header_trPr.append(tbl_header)
    for row in table.rows:
        row._tr.get_or_add_trPr().append(OxmlElement("w:cantSplit"))
    return table


def add_shot(doc, filename, cap, width_cm=15.4, subdir="v13"):
    path = os.path.join(SHOTS, subdir, filename)
    if not os.path.exists(path):
        path = os.path.join(SHOTS, filename)
    p = doc.add_paragraph()
    p.alignment = WD_ALIGN_PARAGRAPH.CENTER
    p.paragraph_format.space_before = Pt(8)
    p.paragraph_format.space_after = Pt(2)
    p.paragraph_format.keep_with_next = True
    p.add_run().add_picture(path, width=Cm(width_cm))
    caption(doc, cap)


# --------------------------------------------------------------------------
# 文档初始化
# --------------------------------------------------------------------------
doc = Document()

normal = doc.styles["Normal"]
normal.font.name = "Times New Roman"
normal.font.size = Pt(10.5)
normal.element.rPr.rFonts.set(qn("w:eastAsia"), "宋体")
normal.paragraph_format.line_spacing = 1.45

section = doc.sections[0]
section.page_height = Cm(29.7)
section.page_width = Cm(21.0)
section.top_margin = Cm(2.4)
section.bottom_margin = Cm(2.2)
section.left_margin = Cm(2.6)
section.right_margin = Cm(2.4)

footer_p = section.footer.paragraphs[0]
footer_p.alignment = WD_ALIGN_PARAGRAPH.CENTER
footer_run = footer_p.add_run("校园失物招领平台 · 期中实验报告    第 ")
set_cn_font(footer_run, size=9, color=MUTED)
add_page_number(footer_p)

# --------------------------------------------------------------------------
# 封面
# --------------------------------------------------------------------------
for _ in range(3):
    doc.add_paragraph()

p = doc.add_paragraph()
p.alignment = WD_ALIGN_PARAGRAPH.CENTER
run = p.add_run("《Web 应用开发》课程期中考核")
set_cn_font(run, ascii_font="Arial", cn_font="黑体", size=14, color=MUTED)

p = doc.add_paragraph()
p.alignment = WD_ALIGN_PARAGRAPH.CENTER
p.paragraph_format.space_before = Pt(10)
run = p.add_run("实 验 报 告")
set_cn_font(run, ascii_font="Arial", cn_font="黑体", size=34, bold=True, color=BRAND)

p = doc.add_paragraph()
p.alignment = WD_ALIGN_PARAGRAPH.CENTER
p.paragraph_format.space_before = Pt(6)
run = p.add_run("校园失物招领平台")
set_cn_font(run, ascii_font="Arial", cn_font="黑体", size=22, bold=True, color=INK)

p = doc.add_paragraph()
p.alignment = WD_ALIGN_PARAGRAPH.CENTER
run = p.add_run("Campus Lost & Found Platform")
set_cn_font(run, ascii_font="Arial", cn_font="黑体", size=12, color=MUTED)

p = doc.add_paragraph()
p.alignment = WD_ALIGN_PARAGRAPH.CENTER
p.paragraph_format.space_before = Pt(4)
run = p.add_run("基于 Spring Boot 4.1.1 + Java 21 + MySQL 8 + Thymeleaf 的个人项目")
set_cn_font(run, size=11, color=MUTED)

p = doc.add_paragraph()
p.alignment = WD_ALIGN_PARAGRAPH.CENTER
run = p.add_run("含智能配对 · 认领验证 · 事件时间线 · 失物热力图 · 校园地图 · 二维码与接口文档")
set_cn_font(run, size=10, color=BRAND)

for _ in range(4):
    doc.add_paragraph()

info = doc.add_table(rows=5, cols=2)
info.alignment = WD_TABLE_ALIGNMENT.CENTER
labels = ["课程名称", "项目类型", "姓　　名", "学　　号", "完成日期"]
values = ["Web 应用开发（Spring Boot 方向）", "个人项目 · Vibe Coding 实践", "＿＿＿＿＿＿＿＿", "＿＿＿＿＿＿＿＿", "2026 年 11 月"]
for i, (label, value) in enumerate(zip(labels, values)):
    c0, c1 = info.rows[i].cells
    c0.width = Cm(4.2)
    c1.width = Cm(9.0)
    p0 = c0.paragraphs[0]
    p0.alignment = WD_ALIGN_PARAGRAPH.RIGHT
    r0 = p0.add_run(label + "：")
    set_cn_font(r0, cn_font="黑体", size=11, bold=True)
    r1 = c1.paragraphs[0].add_run(value)
    set_cn_font(r1, size=11)

doc.add_page_break()

# --------------------------------------------------------------------------
# 一、项目概述
# --------------------------------------------------------------------------
h1(doc, "一、项目概述")

h2(doc, "1.1 选题背景")
body(doc, "校园内物品遗失与归还是一件高频但低效率的事情。传统的处理方式是张贴纸质启事、在班级群里转发消息，"
          "信息分散、时效性差、无法检索，拾得者与失主之间往往缺少一个统一的对接渠道。"
          "本项目以「让每一件失物都能回家」为出发点，开发一个面向校园场景的失物招领信息平台，"
          "把分散的寻物、招领信息集中到同一处管理，并提供分类、检索、配对与状态跟踪能力。")

h2(doc, "1.2 面向对象与使用场景")
body(doc, "平台面向校园内的学生与教职工两类使用者，围绕以下三个典型场景设计：")
bullet(doc, "失主发布寻物启事：在图书馆丢失雨伞后，填写物品名称、分类、丢失地点与时间，并留下联系方式，供拾得者联系。")
bullet(doc, "拾得者登记失物招领：在教室捡到校园卡后，登记为「失物招领」，注明存放位置（如宿管处、图书馆前台）。")
bullet(doc, "管理人员维护信息：核对物品特征、更新状态（认领中、已归还），清理过期或错误的信息，维护物品分类。")

h2(doc, "1.3 项目目标")
body(doc, "完成一个主题明确、可实际运行、数据真实落库的 Spring Boot 项目，具体目标如下：")
numbered(doc, 1, "使用 Spring Boot 4.1.1 + Java 21 + MySQL 8 + Maven 搭建工程，完成依赖管理与数据库连接配置。")
numbered(doc, 2, "按 Controller / Service / Repository / Entity 分层组织代码，页面模板与静态资源分类存放。")
numbered(doc, 3, "围绕核心业务数据「失物招领信息」实现完整的新增、查询、修改、删除，并与 MySQL 真实交互。")
numbered(doc, 4, "基于 Thymeleaf 开发风格统一的页面，导航清晰、操作顺畅，可在课堂现场演示。")

# --------------------------------------------------------------------------
# 二、需求分析
# --------------------------------------------------------------------------
h1(doc, "二、需求分析")

h2(doc, "2.1 功能需求")
make_table(
    doc,
    ["编号", "功能模块", "功能描述", "对应路由"],
    [
        ["F1", "信息列表与检索", "按关键词、类型、状态、分类组合筛选，分页展示", "GET /items"],
        ["F2", "信息详情", "展示完整信息并累加浏览次数", "GET /items/{id}"],
        ["F3", "发布信息", "表单录入物品信息，服务端校验后写入数据库", "GET/POST /items"],
        ["F4", "编辑信息", "回显原有数据，修改后更新数据库记录", "GET/POST /items/{id}"],
        ["F5", "删除信息", "二次确认后删除记录，返回列表", "POST /items/{id}/delete"],
        ["F6", "状态流转", "待认领 → 认领中 → 已归还，限制非法流转", "POST /items/{id}/status"],
        ["F7", "分类管理", "分类的新增、编辑、删除，被引用时禁止删除", "GET/POST /categories"],
        ["F8", "数据看板", "统计总数、待认领、已归还、近 7 天新增与分类分布", "GET /"],
    ],
    [1.5, 3.2, 7.7, 3.6],
)
caption(doc, "表 2-1  功能需求清单")

h2(doc, "2.2 非功能需求")
bullet(doc, "数据真实性：所有增删改查操作必须落到 MySQL 表，刷新页面后数据保持一致。")
bullet(doc, "输入合法性：标题、地点、联系人、手机号等字段使用 Bean Validation 校验，错误信息回显在字段下方。")
bullet(doc, "业务完整性：分类被失物信息引用时不允许删除；状态只能按规则单向流转。")
bullet(doc, "界面一致性：全站共用一套配色、卡片、按钮与导航规范，适配桌面与移动端。")
bullet(doc, "离线可用：图表、地图、图标、二维码全部本地化，断网环境仍可完整演示。")

h2(doc, "2.3 核心业务流程")
body(doc, "平台的主流程围绕一条「失物招领信息」的生命周期展开：发布 → 检索 → 配对 → 认领 → 归还。"
          "每条信息在数据库中都有明确的状态字段记录其处理进度，状态之间的流转规则由服务层统一约束：")
make_table(
    doc,
    ["当前状态", "允许流转到", "业务含义"],
    [
        ["OPEN（待认领）", "CLAIMED、RETURNED", "信息刚发布，尚无失主确认；也可直接标记为已归还"],
        ["CLAIMED（认领中）", "RETURNED、OPEN", "已有失主联系并核对特征；核对失败可退回待认领"],
        ["RETURNED（已归还）", "OPEN", "物品已交接完成；误操作时可恢复为待认领"],
    ],
    [4.0, 4.4, 7.6],
)
caption(doc, "表 2-2  状态流转规则")

# --------------------------------------------------------------------------
# 三、技术选型
# --------------------------------------------------------------------------
h1(doc, "三、技术选型与开发环境")

h2(doc, "3.1 技术栈")
make_table(
    doc,
    ["层次", "技术 / 组件", "版本", "作用"],
    [
        ["构建工具", "Apache Maven", "3.9.16", "依赖管理与工程构建"],
        ["运行环境", "JDK", "21", "Java 语言运行时（LTS）"],
        ["应用框架", "Spring Boot", "4.1.1", "自动配置、内嵌 Tomcat 11、启动器管理"],
        ["Web 层", "Spring MVC", "7.0.9", "控制器、请求映射、数据绑定与校验"],
        ["持久层", "Spring Data JPA + Hibernate", "4.1.1 / 7.4.5", "实体映射、Repository、动态条件查询"],
        ["数据库", "MySQL", "8.0.43", "业务数据持久化存储"],
        ["模板引擎", "Thymeleaf", "3.1.x", "服务端渲染 HTML 页面"],
        ["校验", "Jakarta Bean Validation", "3.1", "表单字段服务端校验"],
        ["前端", "原生 HTML / CSS / JavaScript", "—", "页面结构与样式，无外部 CDN 依赖"],
    ],
    [2.4, 5.2, 3.0, 5.4],
)
caption(doc, "表 3-1  技术栈说明")

h2(doc, "3.2 开发与运行环境")
make_table(
    doc,
    ["项目", "配置"],
    [
        ["操作系统", "Windows 11（x64）"],
        ["JDK", "Microsoft OpenJDK 21.0.13"],
        ["Maven", "Apache Maven 3.9.16（配置阿里云镜像加速依赖下载）"],
        ["数据库", "MySQL 8.0.43，字符集 utf8mb4，端口 3306"],
        ["构建命令", "mvn clean package -DskipTests"],
        ["启动方式", "mvn spring-boot:run 或 java -jar target/campus-lost-found-0.0.1-SNAPSHOT.jar"],
        ["访问地址", "http://localhost:8080"],
    ],
    [3.4, 12.6],
)
caption(doc, "表 3-2  开发与运行环境")

h2(doc, "3.3 第三方组件与许可证")
body(doc, "在不影响课程要求（Spring Boot 4.1.1 + Java 21 + MySQL 8 + Maven）的前提下，项目引入了五个成熟的开源组件，"
          "全部本地打包、不依赖外部 CDN，保证断网环境也能完整演示。选择标准有三条：许可证宽松、与现有技术栈零冲突、"
          "能直接落到具体业务场景上。")
make_table(
    doc,
    ["组件", "版本", "许可证", "在项目中的用途"],
    [
        ["Apache ECharts", "5.6.0", "Apache-2.0", "失物热力图页面的区域对比堆叠柱状图，悬停显示寻物/招领明细"],
        ["springdoc-openapi", "3.2.0", "Apache-2.0", "自动扫描控制器生成 OpenAPI 3.1 文档与 Swagger UI 界面"],
        ["ZXing", "3.5.4", "Apache-2.0", "把每条信息的详情页地址编码成二维码 PNG，供线下打印张贴"],
        ["Lucide Icons", "sprite", "ISC", "图表、二维码等新增图标的矢量素材（共 2019 个图标）"],
        ["Leaflet", "1.9.4", "BSD-2-Clause", "校园地图交互，用 CRS.Simple 加载本地区域图，不依赖在线瓦片"],
    ],
    [4.2, 2.2, 3.0, 6.6],
)
caption(doc, "表 3-3  第三方组件与许可证")

body(doc, "版本兼容是引入组件时最大的风险点：springdoc 的 2.x 系列面向 Spring Boot 3，只有 3.x 系列声明支持 "
          "Spring Boot 4.1，因此项目选用 3.2.0；ZXing 与 Leaflet 这类库不依赖 Spring 版本，风险较低。"
          "引入后访问 /swagger-ui.html 即可看到全部 JSON 接口的在线文档，也可直接在该页面发起调试请求：")
add_shot(doc, "03-swagger.png", "图 3-1  Swagger UI：自动生成的接口文档（6 个 REST 接口）")

# --------------------------------------------------------------------------
# 四、系统设计
# --------------------------------------------------------------------------
h1(doc, "四、系统设计")

h2(doc, "4.1 分层架构")
body(doc, "工程采用经典的四层结构，自上而下依次为视图层、控制层、业务层、数据访问层，实体与 DTO 作为数据载体贯穿各层。"
          "各层职责单一，依赖方向自上而下，便于课堂讲解与后续扩展。")
make_table(
    doc,
    ["层次", "包路径", "核心类", "职责"],
    [
        ["视图层", "resources/templates", "index、items/*、categories/*、map、heatmap", "页面渲染、统一布局与交互"],
        ["控制层", "controller", "ItemController、CategoryController、InsightController、ApiController", "接收请求、参数绑定、校验结果处理、页面跳转"],
        ["业务层", "service", "ItemService、CategoryService、MatchService、HeatmapService", "业务规则、状态流转、事务边界、统计计算"],
        ["数据访问层", "repository", "ItemRepository、CategoryRepository、ItemEventRepository", "Spring Data JPA 接口，动态条件查询与统计"],
        ["实体 / DTO", "entity、dto", "Item、Category、ItemEvent、ItemForm、ItemView", "数据库映射与数据传递"],
        ["基础设施", "config、exception", "DataInitializer、OpenApiConfig、BusinessException", "初始化数据、接口文档、业务异常"],
    ],
    [2.2, 3.8, 5.2, 4.8],
)
caption(doc, "表 4-1  分层结构与职责")

h2(doc, "4.2 工程目录")
code_block(doc, """
campus-lost-found
├── pom.xml                              Maven 依赖与构建配置
├── README.md                            运行说明
├── sql/schema.sql                       数据库建表脚本
└── src/main
    ├── java/com/campus/lostfound
    │   ├── CampusLostFoundApplication.java
    │   ├── controller/  ItemController  CategoryController  HomeController
    │   │                InsightController  ApiController
    │   ├── service/     ItemService  CategoryService  MatchService
    │   │                HeatmapService  QrCodeService  DashboardStats
    │   ├── repository/  ItemRepository  CategoryRepository  ItemEventRepository
    │   ├── entity/      Item  Category  ItemEvent  ItemType  ItemStatus
    │   ├── dto/         ItemForm  ItemQuery  ItemView  PageResponse
    │   ├── config/      DataInitializer  OpenApiConfig
    │   └── exception/   BusinessException  NotFoundException
    └── resources
        ├── application.yml              数据源 / JPA / Thymeleaf / springdoc 配置
        ├── templates/                   index、items/、categories/、fragments/、map、heatmap
        └── static/                      css、js、img（校园图 / 图标 sprite）、lib（Leaflet）
""")

h2(doc, "4.3 数据库设计")
body(doc, "数据库 campus_lost_found 使用 utf8mb4 字符集，包含三张表：物品分类表 category、失物招领信息表 item 与事件表 item_event，"
          "前两者为一对多关系，item 与 item_event 同样为一对多，通过外键关联。")

h3(doc, "（1）category 物品分类表")
make_table(
    doc,
    ["字段名", "类型", "约束", "说明"],
    [
        ["id", "BIGINT", "PK, AUTO_INCREMENT", "分类主键"],
        ["name", "VARCHAR(20)", "NOT NULL, UNIQUE", "分类名称，如「数码产品」"],
        ["icon", "VARCHAR(8)", "DEFAULT '📦'", "分类图标（Emoji）"],
        ["description", "VARCHAR(100)", "NULL", "分类说明"],
        ["sort_order", "INT", "NOT NULL, CHECK >= 0", "显示排序，值越小越靠前"],
        ["created_at", "DATETIME(6)", "NOT NULL", "创建时间"],
    ],
    [3.2, 3.4, 4.6, 4.8],
)
caption(doc, "表 4-2  category 表结构")

h3(doc, "（2）item 失物招领信息表")
make_table(
    doc,
    ["字段名", "类型", "约束", "说明"],
    [
        ["id", "BIGINT", "PK, AUTO_INCREMENT", "信息主键"],
        ["title", "VARCHAR(60)", "NOT NULL", "物品名称"],
        ["type", "ENUM(LOST/FOUND)", "NOT NULL", "寻物启事 / 失物招领"],
        ["status", "ENUM(OPEN/CLAIMED/RETURNED)", "NOT NULL", "处理状态"],
        ["category_id", "BIGINT", "FK → category(id)", "所属分类"],
        ["location", "VARCHAR(80)", "NOT NULL", "丢失 / 拾得地点"],
        ["event_date", "DATETIME(6)", "NOT NULL", "丢失 / 拾得时间"],
        ["description", "VARCHAR(500)", "NULL", "物品详细描述"],
        ["contact_name", "VARCHAR(30)", "NOT NULL", "联系人"],
        ["contact_phone", "VARCHAR(20)", "NOT NULL", "联系电话（页面按状态打码）"],
        ["verify_question", "VARCHAR(60)", "NULL", "认领验证问题"],
        ["verify_answer", "VARCHAR(60)", "NULL", "认领验证答案"],
        ["view_count", "INT", "NOT NULL DEFAULT 0", "浏览次数"],
        ["created_at", "DATETIME(6)", "NOT NULL", "创建时间"],
        ["updated_at", "DATETIME(6)", "NOT NULL", "更新时间"],
    ],
    [3.2, 4.6, 4.2, 4.0],
)
caption(doc, "表 4-3  item 表结构")

h3(doc, "（3）item_event 事件表")
make_table(
    doc,
    ["字段名", "类型", "约束", "说明"],
    [
        ["id", "BIGINT", "PK, AUTO_INCREMENT", "事件主键"],
        ["item_id", "BIGINT", "FK → item(id)", "关联的失物招领信息"],
        ["type", "ENUM(CREATED/UPDATED/CLAIM/STATUS)", "NOT NULL", "事件类型"],
        ["note", "VARCHAR(200)", "NULL", "事件说明"],
        ["created_at", "DATETIME(6)", "NOT NULL", "事件发生时间"],
    ],
    [3.2, 5.0, 4.6, 3.2],
)
caption(doc, "表 4-4  item_event 表结构")

body(doc, "表结构由 JPA 的 ddl-auto=update 在首次启动时自动生成，同时在 sql/schema.sql 中提供等价的手工建表脚本，"
          "两者字段、类型与约束保持一致，便于在实验报告中核对数据库设计。")

# --------------------------------------------------------------------------
# 五、核心功能实现
# --------------------------------------------------------------------------
doc.add_page_break()
h1(doc, "五、核心功能实现")

h2(doc, "5.1 工程配置")
body(doc, "pom.xml 以 spring-boot-starter-parent 4.1.1 作为父工程统一管理依赖版本，并声明 Web MVC、Thymeleaf、"
          "Spring Data JPA、Validation 与 MySQL 驱动等启动器，另加两个第三方组件：")
code_block(doc, """
<parent>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-parent</artifactId>
    <version>4.1.1</version>
</parent>

<properties>
    <java.version>21</java.version>
</properties>

<dependencies>
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-webmvc</artifactId>
    </dependency>
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-thymeleaf</artifactId>
    </dependency>
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-data-jpa</artifactId>
    </dependency>
    <dependency>
        <groupId>com.mysql</groupId>
        <artifactId>mysql-connector-j</artifactId>
        <scope>runtime</scope>
    </dependency>
    <!-- 二维码 -->
    <dependency>
        <groupId>com.google.zxing</groupId>
        <artifactId>core</artifactId>
        <version>3.5.4</version>
    </dependency>
    <!-- 接口文档 -->
    <dependency>
        <groupId>org.springdoc</groupId>
        <artifactId>springdoc-openapi-starter-webmvc-ui</artifactId>
        <version>3.2.0</version>
    </dependency>
</dependencies>
""")
caption(doc, "代码 5-1  pom.xml 关键依赖")

body(doc, "application.yml 负责数据源、JPA、Thymeleaf 与接口文档的配置。连接串显式指定 UTF-8 编码、东八区时区与 SSL 关闭，"
          "保证中文数据与时间字段的正确读写：")
code_block(doc, """
spring:
  datasource:
    driver-class-name: com.mysql.cj.jdbc.Driver
    url: jdbc:mysql://localhost:3306/campus_lost_found?useUnicode=true&
         characterEncoding=UTF-8&serverTimezone=Asia/Shanghai&useSSL=false&
         allowPublicKeyRetrieval=true
    username: root
    password: "123456"
  jpa:
    hibernate:
      ddl-auto: update
    show-sql: true
  thymeleaf:
    cache: false
    encoding: UTF-8

server:
  port: 8080
  servlet:
    encoding:
      charset: UTF-8
      force: true

springdoc:
  swagger-ui:
    path: /swagger-ui.html
""")
caption(doc, "代码 5-2  application.yml 核心配置")

h2(doc, "5.2 实体映射")
body(doc, "Item 是核心实体，使用 JPA 注解完成表名、字段名、枚举类型与关联关系的映射；枚举以字符串形式存储，"
          "便于数据库直观看懂数据含义。实体还提供了若干只读派生属性（如格式化时间、打码手机号），供页面直接调用：")
code_block(doc, """
@Entity
@Table(name = "item")
public class Item {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private ItemStatus status = ItemStatus.OPEN;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "category_id", nullable = false)
    private Category category;

    @Column(name = "contact_phone", nullable = false, length = 20)
    private String contactPhone;

    @Column(name = "verify_question", length = 60)
    private String verifyQuestion;

    @Column(name = "verify_answer", length = 60)
    private String verifyAnswer;

    /** 手机号打码：未认领前只展示前 3 位与后 4 位 */
    public String getMaskedPhone() {
        if (contactPhone == null || contactPhone.length() < 7) return "***";
        return contactPhone.substring(0, 3) + "****"
                + contactPhone.substring(contactPhone.length() - 4);
    }
}
""")
caption(doc, "代码 5-3  Item 实体映射")

h2(doc, "5.3 数据访问层")
body(doc, "Repository 继承 JpaRepository 获得标准 CRUD 能力，并额外继承 JpaSpecificationExecutor 以支持动态条件查询；"
          "统计类查询使用派生方法名或 JPQL 聚合语句实现：")
code_block(doc, """
public interface ItemRepository
        extends JpaRepository<Item, Long>, JpaSpecificationExecutor<Item> {

    long countByStatus(ItemStatus status);
    long countByCategoryId(Long categoryId);
    List<Item> findTop6ByOrderByCreatedAtDesc();
    List<Item> findByTypeAndIdNot(ItemType type, Long id);

    @Query("select c.name, count(i) from Item i join i.category c "
         + "group by c.id, c.name order by count(i) desc")
    List<Object[]> countGroupByCategory();
}
""")
caption(doc, "代码 5-4  ItemRepository 接口")

h2(doc, "5.4 组合条件查询")
body(doc, "列表页支持「关键词 + 类型 + 状态 + 分类」四类条件的自由组合。服务层通过 Criteria API 动态拼接谓词，"
          "只对非空条件追加 Predicate，从而避免为每种组合单独编写 SQL：")
code_block(doc, """
private Specification<Item> buildSpecification(ItemQuery query) {
    return (root, criteriaQuery, cb) -> {
        List<Predicate> predicates = new ArrayList<>();

        if (query.getKeyword() != null && !query.getKeyword().isBlank()) {
            String like = "%" + query.getKeyword().trim().toLowerCase() + "%";
            predicates.add(cb.or(
                cb.like(cb.lower(root.get("title")), like),
                cb.like(cb.lower(root.get("location")), like),
                cb.like(cb.lower(cb.coalesce(root.get("description"), "")), like)));
        }
        if (query.getType() != null) {
            predicates.add(cb.equal(root.get("type"), query.getType()));
        }
        if (query.getStatus() != null) {
            predicates.add(cb.equal(root.get("status"), query.getStatus()));
        }
        if (query.getCategoryId() != null) {
            predicates.add(cb.equal(root.get("category").get("id"), query.getCategoryId()));
        }
        return cb.and(predicates.toArray(new Predicate[0]));
    };
}
""")
caption(doc, "代码 5-5  Dynamic Specification 组合查询")

h2(doc, "5.5 业务规则与状态流转")
body(doc, "状态流转规则集中在枚举中定义，服务层只负责校验与持久化，避免规则散落在控制器或页面里。"
          "同时分类删除前会检查引用数量，保证数据完整性：")
code_block(doc, """
public enum ItemStatus {
    OPEN("待认领", "status-open"),
    CLAIMED("认领中", "status-claimed"),
    RETURNED("已归还", "status-returned");

    public boolean canMoveTo(ItemStatus target) {
        if (target == null || target == this) return false;
        return switch (this) {
            case OPEN     -> target == CLAIMED || target == RETURNED;
            case CLAIMED  -> target == RETURNED || target == OPEN;
            case RETURNED -> target == OPEN;
        };
    }
}
""")
caption(doc, "代码 5-6  状态流转规则")

h2(doc, "5.6 控制器与表单校验")
body(doc, "ItemController 承担路由分发与视图选择，POST 方法使用 @Valid 触发校验，"
          "BindingResult 收集错误后回填到表单页面，业务异常则转换为页面提示：")
code_block(doc, """
@PostMapping
public String create(@Valid @ModelAttribute("form") ItemForm form,
                     BindingResult bindingResult,
                     Model model,
                     RedirectAttributes redirectAttributes) {
    if (bindingResult.hasErrors()) {
        prepareFormModel(model, "create", null);
        return "items/form";            // 回显错误信息，保留用户输入
    }
    try {
        Item saved = itemService.create(form);
        redirectAttributes.addFlashAttribute("success",
                "已发布「" + saved.getTitle() + "」的失物招领信息");
        return "redirect:/items/" + saved.getId();   // PRG 模式，避免重复提交
    } catch (BusinessException ex) {
        model.addAttribute("errorMessage", ex.getMessage());
        prepareFormModel(model, "create", null);
        return "items/form";
    }
}
""")
caption(doc, "代码 5-7  新增信息的控制器方法")

body(doc, "表单对象 ItemForm 通过注解声明校验规则，未通过校验时页面在对应字段下方直接显示提示文字。"
          "其中手机号使用正则约束，时间字段使用 ISO 格式绑定 HTML5 的 datetime-local 控件：")
code_block(doc, """
public class ItemForm {

    @NotBlank(message = "请填写物品名称")
    @Size(max = 60, message = "物品名称不超过 60 个字符")
    private String title;

    @NotNull(message = "请选择信息类型")
    private ItemType type = ItemType.LOST;

    @NotNull(message = "请选择物品分类")
    private Long categoryId;

    @NotNull(message = "请选择发生时间")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
    private LocalDateTime eventDate;

    @NotBlank(message = "请填写联系电话")
    @Pattern(regexp = "^1[3-9]\\\\d{9}$", message = "请输入 11 位有效手机号")
    private String contactPhone;
}
""")
caption(doc, "代码 5-8  ItemForm 表单校验规则")

h2(doc, "5.7 视图层与统一布局")
body(doc, "Thymeleaf 页面通过 fragments 复用侧边导航、图标库、提示消息与分页组件，各业务页面只关心自己的内容区域，"
          "既保证了风格统一，也减少了重复代码。例如分页组件的调用方式如下：")
code_block(doc, """
<!-- fragments/layout.html 中定义分页组件 -->
<div class="pagination" th:fragment="pager(page, base)" th:if="${page.totalPages > 1}">
    <a th:each="i : ${#numbers.sequence(0, page.totalPages - 1)}"
       th:href="@{${base}(page=${i}, kw=${query.keyword}, type=${query.type},
                          status=${query.status}, categoryId=${query.categoryId})}"
       th:classappend="${i == page.number} ? 'current'"
       th:text="${i + 1}">1</a>
</div>

<!-- 业务页面中的调用 -->
<div th:replace="~{fragments/layout :: pager(${page}, '/items')}"></div>
""")
caption(doc, "代码 5-9  分页组件复用")

# --------------------------------------------------------------------------
# 六、界面展示
# --------------------------------------------------------------------------
doc.add_page_break()
h1(doc, "六、界面设计与运行效果")
body(doc, "界面采用「左侧深色导航 + 右侧浅色内容区」的经典后台布局，主色为校园蓝（#1D4ED8），"
          "辅以卡片圆角、柔和阴影与状态色标签，整体清爽且层级清晰。以下截图均为项目真实运行时的页面。")

add_shot(doc, "01-dashboard.png", "图 6-1  工作台：统计卡片、分类分布与最新发布")
add_shot(doc, "07-items.png", "图 6-2  失物招领列表：组合筛选、卡片式结果与分页")
add_shot(doc, "03-detail-claimed.png", "图 6-3  信息详情：物品信息、处理轨迹与状态操作")
add_shot(doc, "06-form.png", "图 6-4  发布信息：分区表单、认领验证与填写提示")
add_shot(doc, "10-edit.png", "图 6-5  编辑信息：数据回显与类型高亮")
add_shot(doc, "08-categories.png", "图 6-6  分类管理：卡片列表与关联数量")
add_shot(doc, "09-about.png", "图 6-7  项目说明：技术栈、第三方组件与工程结构")

# --------------------------------------------------------------------------
# 七、创新功能
# --------------------------------------------------------------------------
doc.add_page_break()
h1(doc, "七、创新功能设计")

body(doc, "如果只做到「把信息存进数据库、在页面上完成增删改查」，项目虽然合格，但与常见的课程作业区别不大。"
          "本项目在完成全部基本要求之后，围绕失物招领真正的痛点——「谁知道这两条信息是不是同一件东西」——"
          "追加了多个创新模块：智能配对、认领验证、事件时间线、失物热力图与校园地图，"
          "让平台从被动的「信息发布板」变成会主动撮合的助手。")

h2(doc, "7.1 设计思路：从「发布」到「撮合」")
body(doc, "传统的失物招领系统把负担放在用户身上：失主要一页页翻找招领信息，拾得者要反复刷新寻物启事。"
          "但这两类数据在结构上是同一件物品的两个视角，完全可以用程序自动比对。本项目的模块分别解决五个问题：")
bullet(doc, "找不到：智能配对引擎按分类、特征、地点、时间四个维度打分，直接给出「最可能是它」的候选。")
bullet(doc, "不敢认：认领验证问题让只有真正的主人才答得上来，避免物品被冒领。")
bullet(doc, "说不清：事件时间线记录每一次发布、认领与状态变更，处理过程可追溯。")
bullet(doc, "看不清：失物热力图把零散记录汇总成风险分布，提示哪些区域要格外小心。")
bullet(doc, "找不到地方：校园地图把每条统计放回真实位置，扫码或点击即可定位到具体区域。")

h2(doc, "7.2 智能配对引擎")
body(doc, "配对的核心是一个可解释的加权评分函数：对一条寻物启事，取出所有相反类型（失物招领）且尚未归还的记录，"
          "逐条计算四个维度的相似度并累加，总分超过阈值 35 分才作为候选展示，最后按分数倒序取前三条。")
make_table(
    doc,
    ["维度", "权重", "计算方式", "设计理由"],
    [
        ["分类一致", "28", "两条记录的分类 id 相同即得分", "同一类物品是同一件东西的最强信号"],
        ["文本特征", "40", "标题与描述做中文 2-gram 切分，用 Jaccard 系数衡量重合度并放大 3.2 倍", "权重最高，颜色、品牌、外观等描述最能区分类别内的不同物品"],
        ["地点相关", "22", "完全相同 22 分，互相包含 18 分，去后缀后主干词相同 14 分，同区 9 分", "物品通常丢在固定区域，地点相近大幅提升可信度"],
        ["时间接近", "10", "6 小时内 10 分，24 小时内 8 分，72 小时内 5 分，7 天内 3 分", "丢失与拾得时间越接近，越可能是同一次事件"],
    ],
    [2.6, 1.8, 6.6, 5.0],
)
caption(doc, "表 7-1  智能配对评分维度与权重")

body(doc, "文本相似度没有引入任何分词库或外部 AI 服务，而是用最朴素的中文 2-gram 加 Jaccard 系数实现，"
          "既不需要下载模型，也便于在课堂上一步步推导。为了避免把「白色无线」切成「色无」这类碎片展示给用户，"
          "代码里还做了一次「去重叠」：相邻位置重叠的 gram 只保留一个，最终呈现的是正常的词：")
code_block(doc, """
private MatchResult evaluate(Item a, Item b) {
    int score = 0;
    List<String> reasons = new ArrayList<>();

    // 1) 分类一致 +28
    if (a.getCategory().getId().equals(b.getCategory().getId())) {
        score += 28;
        reasons.add("同属「" + a.getCategory().getName() + "」");
    }

    // 2) 文本特征 +40（中文 2-gram + Jaccard）
    Set<String> ta = tokens(text(a));
    Set<String> tb = tokens(text(b));
    double jaccard = jaccard(ta, tb);
    int textScore = (int) Math.round(Math.min(1.0, jaccard * 3.2) * 40);
    score += textScore;
    List<String> common = commonGrams(tokens(a.getTitle()), tokens(b.getTitle()), a.getTitle());
    if (textScore >= 12 && !common.isEmpty()) {
        reasons.add("特征重合：" + String.join("、", common));
    }

    // 3) 地点相关 +22   4) 时间接近 +10（略）
    score += locationScore(a.getLocation(), b.getLocation());
    score += timeScore(hoursBetween(a, b));

    return new MatchResult(b, Math.min(score, 100), reasons);
}
""")
caption(doc, "代码 7-1  配对评分核心实现")

body(doc, "演示数据中特意准备了两组「同一件物品」的记录：黑色折叠雨伞与交至服务台的黑色三折雨伞、"
          "白色无线耳机充电盒与其含耳机的招领记录，实测均得到 100% 匹配度；"
          "其余仅分类相同的记录得分在 36–41 分之间，被标记为「可能相关」，由用户自行判断。")

add_shot(doc, "04-matches.png", "图 7-1  智能配对中心：每条寻物启事自动带出候选与匹配理由", subdir="v11/cropped")

h2(doc, "7.3 认领验证与隐私保护")
body(doc, "失物招领涉及手机号等个人信息，直接公开存在被骚扰或冒领的风险。本项目让发布者在发布时设置一道验证问题，"
          "例如「伞柄的防滑胶是什么颜色？」；未认领时详情页只显示打码号码 137****3403，"
          "认领者必须答对问题才能推进状态并看到完整联系方式。")
body(doc, "答案比对做了归一化处理：去掉空格与中英文标点、统一小写后再比较，避免「灰色」「灰 色」「灰色。」被判为不同。"
          "验证通过后，状态自动流转到「认领中」，同时写入一条认领事件，形成完整的处理痕迹：")
code_block(doc, """
@Transactional
public Item claim(Long id, String answer) {
    Item item = getById(id);
    if (item.getStatus() == ItemStatus.RETURNED) {
        throw new BusinessException("该物品已归还，无需再次认领");
    }
    if (item.getStatus() == ItemStatus.CLAIMED) {
        throw new BusinessException("该信息已处于认领中，请直接联系发布者核对");
    }
    if (item.isVerifyRequired() && !normalize(answer).equals(normalize(item.getVerifyAnswer()))) {
        throw new BusinessException("验证答案不正确，请再仔细回忆物品特征");
    }
    item.setStatus(ItemStatus.CLAIMED);
    Item saved = itemRepository.save(item);
    record(saved, ItemEventType.CLAIM,
            "通过验证问题「" + item.getVerifyQuestion() + "」，进入认领环节");
    return saved;
}

/** 忽略大小写、空白与常见标点 */
private String normalize(String text) {
    return text == null ? "" : text
            .replaceAll("[\\\\s\\\\p{Punct}，。、；：？！“”‘’（）《》【】]", "")
            .toLowerCase();
}
""")
caption(doc, "代码 7-2  认领验证与状态推进")

add_shot(doc, "02-detail-open.png", "图 7-2  认领验证：手机号打码、验证问题与认领入口", subdir="v11/cropped")

h2(doc, "7.4 事件时间线")
body(doc, "为了让「谁在什么时候把这条信息推进到哪一步」有据可查，项目新增了 item_event 表，"
          "记录发布、更新、认领、状态变更四类事件。它不参与核心 CRUD，却是把零散操作串成故事的关键。")
make_table(
    doc,
    ["字段", "类型", "说明"],
    [
        ["id", "BIGINT", "主键"],
        ["item_id", "BIGINT", "外键，关联 item"],
        ["type", "ENUM", "CREATED / UPDATED / CLAIM / STATUS"],
        ["note", "VARCHAR(200)", "事件说明，例如「状态变更为『已归还』」"],
        ["created_at", "DATETIME(6)", "事件发生时间"],
    ],
    [3.4, 4.2, 8.4],
)
caption(doc, "表 7-2  item_event 事件表结构")
body(doc, "事件写入被封装在 ItemService 的私有方法中，创建、更新、状态流转、认领四个入口各调用一次，"
          "控制器完全不需要关心：")
code_block(doc, """
private void record(Item item, ItemEventType type, String note) {
    eventRepository.save(new ItemEvent(item, type, note));
}

// 各业务方法内：
record(saved, ItemEventType.CREATED, "发布了一条「" + saved.getType().getLabel() + "」信息");
record(saved, ItemEventType.STATUS,  "状态变更为「" + target.getLabel() + "」");
""")
caption(doc, "代码 7-3  事件记录")

h2(doc, "7.5 失物热力图")
body(doc, "热力图解决的是另一个问题：数据里只有「图书馆三楼自习区」这样的自由文本，无法直接统计。"
          "项目内置了一张校园区域关键词表（图书馆、教学楼、实验楼、食堂、体育馆、田径场、宿舍区、服务台），"
          "用正则把每条记录归并到对应区域，再按各区域记录数在最大值中的相对占比划分 0–4 级热度，"
          "颜色越深代表越容易丢东西，点击任意区域即可下钻到该地点的信息列表。"
          "处理轨迹则直接展示在详情页主信息卡下方（见图 6-3），发布、认领验证、状态变更按时间倒序排列，"
          "一眼就能看清这条信息经历过什么。")
add_shot(doc, "02-heatmap-charts.png", "图 7-3  失物热力图：ECharts 区域对比 + 热力卡片")

h2(doc, "7.6 第三方组件的落地")
body(doc, "引入组件不是为了“堆技术”，而是各自解决一个具体问题。ECharts 让热力图从色块升级为可交互的对比图表（见图 7-3）："
          "横向对比各区域的寻物与招领数量，鼠标悬停即可看到明细与合计，图例会随数据自动更新；"
          "ZXing 则把线上信息延伸到线下——详情页右侧生成该页地址的二维码，打印后贴在物品处或公告栏，"
          "路人扫码即可打开详情，配合“认领验证”形成完整的线下闭环。")

add_shot(doc, "01-detail-qr.png", "图 7-4  详情页：右栏底部由 ZXing 生成的二维码卡片")

body(doc, "两点实现细节值得说明：其一，ECharts 的图表数据通过 Thymeleaf 的 JS 内联语法 "
          "/*[[${zones}]]*/ 直接注入，无需额外 Ajax 请求；其二，二维码内容使用 "
          "ServletUriComponentsBuilder 从当前请求推导出绝对地址，部署到不同主机或端口时无需修改配置。")

h2(doc, "7.7 物品实物照片")
body(doc, "文字描述再详细，也不如一张照片直观。项目为每条失物招领信息增加了 image_url 字段，"
          "列表页以 16:10 封面图呈现，详情页展示可点击放大的大图；没有照片的记录自动回退为分类 Emoji 图标，"
          "不影响原有布局。")
body(doc, "演示数据的 12 条记录全部配上了与物品对应的实物照片，图片统一裁剪为 800×600、压缩质量 82，"
          "整体约 700 KB，全部存放在 static/img/items/ 下，不依赖任何图片 CDN。"
          "发布与编辑页面还提供了「内置图库」：11 张缩略图，点一下就把地址填进输入框，"
          "避免让用户自己去拼图片路径。")

add_shot(doc, "01-items-photo.png", "图 7-5  列表页：每条信息以实物照片作为封面，徽章浮于图片之上", subdir="v14")
add_shot(doc, "02-detail-photo.png", "图 7-6  详情页：物品大图、描述与二维码在同一屏内完成核对", subdir="v14")

body(doc, "图片来源说明：照片取自 Pexels 免费图库（Pexels License，允许免费商用与修改），"
          "选取后统一裁切以保持卡片视觉一致。为了图文一致，演示数据中原本的「粉色保温杯」按实际照片调整为「深蓝色保温杯」，"
          "验证问题与描述同步更新——这类细节如果不处理，演示时很容易被注意到。")

h2(doc, "7.8 校园地图：把失物放回真实位置")
body(doc, "热力图回答的是「哪个区域多」，地图回答的是「到底在哪」。项目用 Leaflet 把杨林校区区域图做成可交互地图："
          "每个区域按坐标打上标记，标记上的数字是该区域的信息总数，点击即可看到寻物 / 招领明细，并可直接跳转到筛选结果。")
body(doc, "关键设计是不使用任何在线地图瓦片。Leaflet 的 CRS.Simple 允许把一张普通图片当作地图坐标系使用："
          "把区域图的左上角设为原点，图片像素坐标就直接是地图坐标，因此断网也能完整显示。"
          "区域与坐标的对应关系集中写在 HeatmapService 的 ZoneDef 中，需要调整位置时只改两个数字即可：")
code_block(doc, """
private static final List<ZoneDef> DEFS = List.of(
        new ZoneDef("图书馆",     "📚", "图书馆",            735, 430),
        new ZoneDef("第二教学楼", "🏫", "第二教学|二教",      455, 700),
        new ZoneDef("第三教学楼", "🏫", "第三教学|三教",      645, 700),
        new ZoneDef("实验楼",     "🔬", "实验楼|机房",        500, 460),
        new ZoneDef("食堂",       "🍚", "食堂",              530, 240),
        new ZoneDef("体育馆",     "🏸", "体育馆|球场|羽毛球", 150, 575),
        new ZoneDef("田径场",     "🏃", "田径|操场|看台",      300, 620),
        new ZoneDef("宿舍区",     "🏠", "宿舍",              830, 400),
        new ZoneDef("服务台",     "🛎️", "服务台|学生会|前台",  590, 330));
""")
caption(doc, "代码 7-4  区域定义与地图像素坐标")

body(doc, "实现过程中遇到一次很有代表性的调试：页面地图区域一片空白，浏览器一直处于 loading 状态。"
          "用 CDP 检查 document.readyState 才发现 HTML 在 JS 中被截断——模板里的二维数组写法 "
          "[[0, 0], [917, 1078]] 与 Thymeleaf 的内联表达式语法 [[...]] 冲突，模板引擎在渲染到此处时就中断了。"
          "解决办法是把二维数组拆成两个一维变量再组合，并留下注释提醒。这类「看起来像浏览器卡死、其实是模板语法问题」的经历，"
          "是本次项目里最有价值的一次排查。")
add_shot(doc, "01-map.png", "图 7-7  校园地图：9 个区域按像素坐标打点，右侧可点击定位")

h2(doc, "7.9 创新点小结")
make_table(
    doc,
    ["对比项", "常规课程作业", "本项目"],
    [
        ["核心定位", "信息发布板，用户自己翻找", "撮合助手，系统主动推荐候选"],
        ["算法", "无", "四维加权评分 + 中文 2-gram Jaccard + 去重叠"],
        ["隐私保护", "手机号明文展示", "打码 + 验证问题，答对方可见"],
        ["可追溯性", "只有最终状态", "item_event 记录完整处理轨迹"],
        ["数据价值", "只能逐条查看", "热力图 + 地图把个体经验汇总为空间分布"],
        ["技术广度", "单一 CRUD 技术栈", "ECharts + ZXing + Leaflet + OpenAPI 四层能力"],
    ],
    [3.0, 6.0, 7.0],
)
caption(doc, "表 7-3  与常规实现的对比")

# --------------------------------------------------------------------------
# 八、测试
# --------------------------------------------------------------------------
doc.add_page_break()
h1(doc, "八、测试与运行结果")

h2(doc, "8.1 测试环境")
body(doc, "测试在本地开发环境进行：Windows 11 + JDK 21 + MySQL 8.0.43，应用以 mvn spring-boot:run 启动，"
          "通过浏览器与 HTTP 请求逐项验证功能，并直接在 MySQL 中查询数据以确认落库结果。")

h2(doc, "8.2 功能测试用例")
make_table(
    doc,
    ["编号", "测试用例", "操作步骤", "预期结果", "实际结果"],
    [
        ["T01", "新增信息", "填写完整表单后点击「发布信息」", "跳转详情页，列表与数据库出现新记录", "通过"],
        ["T02", "条件查询", "输入关键词并查询", "仅显示匹配记录，总数正确", "通过"],
        ["T03", "分页", "列表页点击第 2 页", "展示第 9–10 条记录，页码高亮正确", "通过"],
        ["T04", "编辑回显", "打开 /items/2/edit", "类型、分类、时间、联系人均正确回显", "通过"],
        ["T05", "保存修改", "修改标题与类型后提交", "详情页与数据库字段同步更新", "通过"],
        ["T06", "状态流转", "标记为「认领中」再改回「待认领」", "状态字段依次变化，提示信息正确", "通过"],
        ["T07", "删除信息", "详情页点击删除并确认", "记录被删除，再次访问返回 404", "通过"],
        ["T08", "表单校验", "提交空标题、空分类、错误手机号", "页面回显三条校验错误，数据未入库", "通过"],
        ["T09", "分类唯一性", "创建同名分类「数码产品」", "提示分类已存在，不写入数据库", "通过"],
        ["T10", "分类删除保护", "删除仍有信息的分类", "提示存在关联信息，删除被阻止", "通过"],
        ["T11", "404 处理", "访问 /items/999", "返回自定义 404 页面", "通过"],
        ["T12", "中文与时间", "录入中文标题与 datetime-local 时间", "页面与数据库均正确显示，无乱码", "通过"],
        ["T13", "智能配对命中", "打开 /matches 查看雨伞与耳机盒", "两组同一物品的记录均显示 100% 匹配", "通过"],
        ["T14", "认领失败", "对雨伞提交错误答案「白色」", "提示答案不正确，状态仍为待认领", "通过"],
        ["T15", "认领成功", "提交正确答案「灰色」", "状态变为认领中，新增 1 条认领事件", "通过"],
        ["T16", "隐私保护", "待认领状态查看详情页", "手机号显示为 137****3403", "通过"],
        ["T17", "热力图统计", "打开 /heatmap", "图书馆显示 3 条并被标为高发区域", "通过"],
        ["T18", "二维码生成", "访问 /items/1/qrcode", "返回 image/png，扫码可打开该信息详情页", "通过"],
        ["T19", "ECharts 图表", "打开 /heatmap", "柱状图正确渲染 10 个区域，图例与悬停正常", "通过"],
        ["T20", "接口文档", "打开 /swagger-ui.html", "列出 6 个 REST 接口，标题与描述中文正常", "通过"],
        ["T21", "REST 接口", "GET /api/items?size=2", "返回 JSON 分页结构，联系方式已打码", "通过"],
        ["T22", "校园地图", "打开 /map", "本地校区图正常显示，9 个区域标记位置正确", "通过"],
        ["T23", "地图交互", "点击右侧「图书馆」索引", "地图平移到图书馆并弹出该区域摘要", "通过"],
    ],
    [1.3, 2.8, 5.0, 5.1, 1.8],
    font_size=9,
)
caption(doc, "表 8-1  功能测试用例与结果")

h2(doc, "8.3 数据库验证")
body(doc, "以删除测试为例，执行删除操作后直接在 MySQL 中统计记录数，确认数据确实被删除，"
          "说明页面操作与数据库真实交互。下表为执行下列查询后 item 表中的真实数据：")
code_block(doc, "mysql> SELECT id, title, type, status FROM campus_lost_found.item ORDER BY id;", size=9)
make_table(
    doc,
    ["id", "title", "type", "status"],
    [
        ["1", "黑色折叠雨伞", "LOST", "CLAIMED"],
        ["2", "校园一卡通（学号 2023）", "FOUND", "CLAIMED"],
        ["3", "白色无线耳机充电盒", "LOST", "OPEN"],
        ["4", "宿舍门禁钥匙（带蓝色钥匙扣）", "FOUND", "RETURNED"],
        ["5", "《数据结构（C 语言版）》教材", "LOST", "OPEN"],
        ["6", "灰色双肩背包", "FOUND", "OPEN"],
        ["7", "近视眼镜（黑框）", "LOST", "CLAIMED"],
        ["8", "银色 U 盘 32G", "FOUND", "RETURNED"],
        ["9", "粉色保温杯", "LOST", "OPEN"],
        ["10", "蓝色运动外套", "FOUND", "OPEN"],
        ["11", "黑色三折雨伞（交至服务台）", "FOUND", "OPEN"],
        ["12", "白色无线耳机充电盒（含耳机）", "FOUND", "OPEN"],
    ],
    [1.4, 8.2, 3.0, 3.4],
    font_size=9,
)
caption(doc, "表 8-2  item 表数据（MySQL 真实查询结果，12 rows）")

h2(doc, "8.4 异常与边界测试")
bullet(doc, "访问不存在的记录：抛出 NotFoundException，统一返回 404 页面，不暴露堆栈信息。")
bullet(doc, "非法状态流转（如「已归还」→「认领中」）：服务层拦截并回显业务提示，数据库状态不变。")
bullet(doc, "删除被引用的分类：先统计 countByCategoryId，大于 0 则拒绝删除，避免外键错误。")
bullet(doc, "表单提交重复点击：前端脚本在提交后禁用按钮，后端使用 PRG（Post-Redirect-Get）模式避免重复写入。")
bullet(doc, "认领答案格式差异：提交「灰 色。」仍能通过归一化比对，避免因标点空格误判。")
bullet(doc, "地图坐标越界：setMaxBounds 限制平移范围，避免把校园图拖出视野。")

# --------------------------------------------------------------------------
# 九、AI 辅助开发
# --------------------------------------------------------------------------
h1(doc, "九、Vibe Coding 与 AI 辅助开发过程")
body(doc, "本项目按课程要求采用 Vibe Coding 的方式完成：由我用自然语言描述需求与约束，AI 生成代码草案，"
          "我再阅读、运行、验证并逐步修正，整个过程形成「描述 → 生成 → 运行 → 反馈 → 迭代」的闭环。"
          "具体实践可以归纳为以下几点：")
numbered(doc, 1, "先定契约再写代码：先明确实体字段、路由表与页面清单，再让 AI 按契约生成 Controller 与模板，减少返工。")
numbered(doc, 2, "以运行结果为准：每完成一个模块立即启动应用、访问页面并查询数据库，用真实行为验证生成结果，而不是只看代码。")
numbered(doc, 3, "暴露问题而不是让 AI 猜：把报错日志、页面截图与数据库查询结果一起反馈，定位效率明显高于宽泛描述。")
numbered(doc, 4, "人工把关关键决策：分层结构、表结构、状态流转规则与校验策略由我确定，AI 负责实现与补全细节。")
body(doc, "在本次实践中，AI 主要承担了三类工作：一是脚手架与重复代码（依赖配置、实体 getter/setter、模板结构）；"
          "二是样式与交互的实现（卡片、徽章、响应式布局、图表配置）；三是问题排查（依赖下载缓慢时改用镜像、"
          "Thymeleaf 内联语法冲突导致的页面截断等）。这些工作如果手写需要数小时，借助 AI 后可以在较短时间完成初版，"
          "把精力集中在业务设计与验证上。")

# --------------------------------------------------------------------------
# 十、总结
# --------------------------------------------------------------------------
h1(doc, "十、总结与展望")
h2(doc, "10.1 完成情况")
body(doc, "项目已经实现预期的全部功能：以「失物招领信息」为核心业务数据完成了新增、查询、修改、删除的完整闭环，"
          "分类管理作为从属数据同样具备完整 CRUD；所有操作均通过页面完成并真实写入 MySQL；"
          "页面风格统一，导航清晰，可在课堂现场完整演示。在此基础上还完成了智能配对、认领验证、"
          "事件时间线、失物热力图、校园地图与二维码六个扩展模块，并对外提供了 REST 接口与在线文档。")

h2(doc, "10.2 收获")
bullet(doc, "理解了 Spring Boot 的自动配置思想：只需少量 YAML 配置即可完成数据源、JPA 与模板引擎的整合。")
bullet(doc, "掌握了分层开发的方法：Controller 只处理请求与视图，Service 承载业务规则与事务，Repository 负责数据访问。")
bullet(doc, "体会到 JPA 的便利与代价：ddl-auto 与派生查询提升效率，但动态查询、懒加载与 N+1 问题需要主动设计。")
bullet(doc, "第一次把「算法」落进业务：用最朴素的 2-gram 与 Jaccard 做出了可解释、可调参、能讲清楚的匹配引擎。")
bullet(doc, "学会了用工具定位问题：CDP 检查 readyState、对比渲染后的 HTML、逐资源测速，比反复改代码更有效。")
bullet(doc, "认识到 AI 辅助开发的边界：AI 能快速产出可运行代码，但需求拆解、验证与质量判断仍依赖开发者本身。")

h2(doc, "10.3 不足与改进方向")
bullet(doc, "暂未实现用户体系与登录鉴权，任何访问者都可以编辑或删除信息，后续可引入 Spring Security 区分「发布者」与「管理员」。")
bullet(doc, "物品图片目前以文字描述代替，可增加文件上传与缩略图压缩（Thumbnailator），进一步提升核对效率。")
bullet(doc, "配对算法仍基于字面相似度，可引入向量化语义匹配（如本地部署的小型文本嵌入模型）提升召回率。")
bullet(doc, "缺少消息通知能力，可在配对成功或状态变化时通过邮件或站内信提醒双方。")
bullet(doc, "可补充单元测试与集成测试（如 MockMvc 测试 CRUD 与认领接口），并引入 Flyway 管理数据库版本。")

doc.save(OUT)
print("saved:", OUT)
print("paragraphs:", len(doc.paragraphs), "tables:", len(doc.tables))
