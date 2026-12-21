package com.campus.lostfound.config;

import com.campus.lostfound.entity.Category;
import com.campus.lostfound.entity.AppUser;
import com.campus.lostfound.entity.Item;
import com.campus.lostfound.entity.ItemEvent;
import com.campus.lostfound.entity.ItemEventType;
import com.campus.lostfound.entity.ItemStatus;
import com.campus.lostfound.entity.ItemType;
import com.campus.lostfound.entity.Role;
import com.campus.lostfound.repository.CategoryRepository;
import com.campus.lostfound.repository.ItemEventRepository;
import com.campus.lostfound.repository.ItemRepository;
import com.campus.lostfound.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 首次启动时写入演示数据，保证页面一打开就有内容可看。
 */
@Component
public class DataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private final CategoryRepository categoryRepository;
    private final ItemRepository itemRepository;
    private final ItemEventRepository eventRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(CategoryRepository categoryRepository, ItemRepository itemRepository,
                           ItemEventRepository eventRepository, UserRepository userRepository,
                           PasswordEncoder passwordEncoder) {
        this.categoryRepository = categoryRepository;
        this.itemRepository = itemRepository;
        this.eventRepository = eventRepository;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (userRepository.findByUsername("admin").isEmpty()) {
            AppUser admin = new AppUser();
            admin.setUsername("admin");
            admin.setDisplayName("系统管理员");
            admin.setEmail("admin@campus.local");
            admin.setPassword(passwordEncoder.encode("Admin@123456"));
            admin.setRole(Role.ADMIN);
            admin.setEnabled(true);
            userRepository.save(admin);
            log.info("已初始化管理员账号 admin / Admin@123456");
        }

        if (userRepository.findByUsername("student").isEmpty()) {
            AppUser student = new AppUser();
            student.setUsername("student");
            student.setDisplayName("示例用户");
            student.setEmail("student@campus.local");
            student.setPassword(passwordEncoder.encode("Student@123456"));
            student.setRole(Role.USER);
            student.setEnabled(true);
            student.setSecurityQuestion("我的第一所学校是？");
            student.setSecurityAnswer(passwordEncoder.encode("示例大学"));
            userRepository.save(student);
            log.info("已初始化演示用户账号 student / Student@123456");
        }

        if (categoryRepository.count() == 0) {
            Map<String, Category> created = new LinkedHashMap<>();
            created.put("图书资料", category("图书资料", "📚", "教材、笔记本、复习资料", 1));
            created.put("数码产品", category("数码产品", "💻", "手机、耳机、U 盘、充电器", 2));
            created.put("钥匙门禁", category("钥匙门禁", "🔑", "宿舍钥匙、校园卡、门禁卡", 3));
            created.put("包袋物品", category("包袋物品", "🎒", "背包、手提袋、雨伞、水杯", 4));
            created.put("证件卡片", category("证件卡片", "🪪", "学生证、身份证、银行卡", 5));
            created.put("衣物配饰", category("衣物配饰", "👕", "外套、围巾、眼镜、手表", 6));
            categoryRepository.saveAll(created.values());
            log.info("已初始化 {} 个物品分类", created.size());

            if (itemRepository.count() == 0) {
                seedItems(created);
                log.info("已初始化演示失物招领信息 {} 条", itemRepository.count());
            }
        }
    }

    private Category category(String name, String icon, String desc, int sort) {
        Category category = new Category();
        category.setName(name);
        category.setIcon(icon);
        category.setDescription(desc);
        category.setSortOrder(sort);
        return category;
    }

    private void seedItems(Map<String, Category> categories) {
        List<Item> items = List.of(
                item("黑色折叠雨伞", ItemType.LOST, "包袋物品", categories,
                        "图书馆三楼自习区", 2, "一把黑色三折雨伞，伞柄有一圈灰色防滑胶，伞面上有细小白点。",
                        "林晓", "13800001201", ItemStatus.OPEN),
                item("校园一卡通（学号 2023）", ItemType.FOUND, "证件卡片", categories,
                        "第二教学楼 203 教室", 1, "课后在倒数第三排座位捡到一张校园卡，卡面姓名已做打码处理，请失主描述卡号后四位。",
                        "周启明", "13900002302", ItemStatus.CLAIMED),
                item("白色无线耳机充电盒", ItemType.LOST, "数码产品", categories,
                        "东区食堂二楼", 3, "白色充电盒，盒盖内侧贴了一张小熊贴纸，耳机本体不在盒内。",
                        "陈雨桐", "13700003403", ItemStatus.OPEN),
                item("宿舍门禁钥匙（带蓝色钥匙扣）", ItemType.FOUND, "钥匙门禁", categories,
                        "6 号宿舍楼一层门厅", 4, "一把钥匙配蓝色硅胶钥匙扣，钥匙上刻有房间号，已交至宿管处登记。",
                        "宿管 王阿姨", "13600004504", ItemStatus.RETURNED),
                item("《数据结构（C 语言版）》教材", ItemType.LOST, "图书资料", categories,
                        "实验楼 B305 机房", 5, "教材扉页写有姓名和班级，书内夹着两张手写复习笔记。",
                        "赵子涵", "13500005605", ItemStatus.OPEN),
                item("灰色双肩背包", ItemType.FOUND, "包袋物品", categories,
                        "操场看台第三排", 1, "灰色双肩包，内含一本高数练习册和一支黑色钢笔，无贵重物品。",
                        "学生会 服务台", "13400006706", ItemStatus.OPEN),
                item("近视眼镜（黑框）", ItemType.LOST, "衣物配饰", categories,
                        "体育馆羽毛球场", 6, "黑框近视眼镜，镜腿内侧有轻微磨损，装在深蓝色眼镜盒里。",
                        "孙嘉禾", "13300007807", ItemStatus.CLAIMED),
                item("银色 U 盘 32G", ItemType.FOUND, "数码产品", categories,
                        "图书馆自助借还机旁", 7, "银色金属外壳 U 盘，挂绳上写着「课程设计」字样，已交由图书馆前台保管。",
                        "图书馆 前台", "13200008908", ItemStatus.RETURNED),
                item("深蓝色保温杯", ItemType.LOST, "包袋物品", categories,
                        "第三教学楼一层饮水机旁", 2, "深蓝色 500ml 保温杯，杯身贴有一张卡通猫咪贴纸，杯盖有磕碰痕迹。",
                        "李思远", "13100009009", ItemStatus.OPEN),
                item("蓝色运动外套", ItemType.FOUND, "衣物配饰", categories,
                        "田径场东侧看台", 8, "蓝色连帽运动外套，左胸有校运会标志，口袋内有一张食堂餐票。",
                        "体育部 值班室", "13000000110", ItemStatus.OPEN),
                // 与「黑色折叠雨伞」高度相似的招领记录，用于演示智能配对
                item("黑色三折雨伞（交至服务台）", ItemType.FOUND, "包袋物品", categories,
                        "图书馆三楼自习区", 2, "黑色三折雨伞，伞柄有一圈灰色防滑胶，伞面上有细小白点，已交至图书馆服务台。",
                        "图书馆 前台", "13700001234", ItemStatus.OPEN),
                // 与「白色无线耳机充电盒」高度相似的招领记录
                item("白色无线耳机充电盒（含耳机）", ItemType.FOUND, "数码产品", categories,
                        "东区食堂二楼", 3, "白色充电盒，盒盖内侧贴了一张小熊贴纸，盒内装着一对白色无线耳机。",
                        "食堂 值班员", "13900005678", ItemStatus.OPEN));

        // 演示认领验证问题：只有真正的主人才能答对
        Map<String, String[]> verify = Map.ofEntries(
                Map.entry("黑色折叠雨伞", new String[]{"伞柄的防滑胶是什么颜色？", "灰色"}),
                Map.entry("白色无线耳机充电盒", new String[]{"盒盖内侧的贴纸图案是什么？", "小熊"}),
                Map.entry("《数据结构（C 语言版）》教材", new String[]{"书内夹着什么？", "复习笔记"}),
                Map.entry("深蓝色保温杯", new String[]{"杯身的贴纸是什么图案？", "猫咪"}),
                Map.entry("近视眼镜（黑框）", new String[]{"眼镜装在同什么颜色的盒子里？", "深蓝色"}),
                Map.entry("银色 U 盘 32G", new String[]{"挂绳上写着哪几个字？", "课程设计"}),
                Map.entry("灰色双肩背包", new String[]{"包内那支笔是什么颜色？", "黑色"}),
                Map.entry("蓝色运动外套", new String[]{"外套左胸是什么标志？", "校运会"}),
                Map.entry("黑色三折雨伞（交至服务台）", new String[]{"伞柄的防滑胶是什么颜色？", "灰色"}),
                Map.entry("白色无线耳机充电盒（含耳机）", new String[]{"盒子里现在装着什么？", "耳机"}));
        for (Item item : items) {
            String[] qa = verify.get(item.getTitle());
            if (qa != null) {
                item.setVerifyQuestion(qa[0]);
                item.setVerifyAnswer(qa[1]);
            }
        }

        // 为每条演示数据配上实物照片（图片位于 static/img/items）
        Map<String, String> photos = Map.ofEntries(
                Map.entry("黑色折叠雨伞", "/img/items/umbrella.jpg"),
                Map.entry("黑色三折雨伞（交至服务台）", "/img/items/umbrella.jpg"),
                Map.entry("校园一卡通（学号 2023）", "/img/items/card.jpg"),
                Map.entry("白色无线耳机充电盒", "/img/items/earbuds-case.jpg"),
                Map.entry("白色无线耳机充电盒（含耳机）", "/img/items/earpods.jpg"),
                Map.entry("宿舍门禁钥匙（带蓝色钥匙扣）", "/img/items/keys.jpg"),
                Map.entry("《数据结构（C 语言版）》教材", "/img/items/textbook.jpg"),
                Map.entry("灰色双肩背包", "/img/items/backpack.jpg"),
                Map.entry("近视眼镜（黑框）", "/img/items/glasses.jpg"),
                Map.entry("银色 U 盘 32G", "/img/items/usb-drive.jpg"),
                Map.entry("深蓝色保温杯", "/img/items/thermos.jpg"),
                Map.entry("蓝色运动外套", "/img/items/jacket.jpg"));
        for (Item item : items) {
            item.setImageUrl(photos.get(item.getTitle()));
        }

        itemRepository.saveAll(items);

        // 为每条演示数据补一条"发布"事件，详情页的处理轨迹才有内容
        for (Item item : items) {
            ItemEvent event = new ItemEvent(item, ItemEventType.CREATED,
                    "发布了一条「" + item.getType().getLabel() + "」信息");
            event.setCreatedAt(item.getCreatedAt());
            eventRepository.save(event);
            if (item.getStatus() != ItemStatus.OPEN) {
                ItemEvent claimed = new ItemEvent(item, ItemEventType.STATUS,
                        "状态变更为「" + item.getStatus().getLabel() + "」");
                claimed.setCreatedAt(item.getCreatedAt().plusHours(3));
                eventRepository.save(claimed);
            }
        }
    }

    private Item item(String title, ItemType type, String categoryName, Map<String, Category> categories,
                      String location, int daysAgo, String description,
                      String contactName, String contactPhone, ItemStatus status) {
        Item item = new Item();
        item.setTitle(title);
        item.setType(type);
        item.setCategory(categories.get(categoryName));
        item.setLocation(location);
        item.setEventDate(LocalDateTime.now().minusDays(daysAgo).withHour(10).withMinute(30).withSecond(0).withNano(0));
        item.setDescription(description);
        item.setContactName(contactName);
        item.setContactPhone(contactPhone);
        item.setStatus(status);
        item.setViewCount((int) (Math.random() * 60) + 5);
        item.setCreatedAt(LocalDateTime.now().minusDays(daysAgo).plusHours(2).withMinute(5).withSecond(0).withNano(0));
        return item;
    }
}
