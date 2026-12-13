package com.longwt.library.config;

import com.longwt.library.entity.*;
import com.longwt.library.repository.*;
import org.slf4j.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import java.util.*;

/**
 * AI辅助：Kimi生成演示数据初稿；初始口令仅来自环境变量，密码落库前使用BCrypt编码。
 */
@Component
@Profile("!test")
public class DataInitializer implements CommandLineRunner {
    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);
    private final UserAccountRepository users; private final CategoryRepository categories; private final BookRepository books;
    private final PasswordEncoder encoder; private final boolean seedEnabled; private final String adminPassword; private final String readerPassword;
    public DataInitializer(UserAccountRepository users, CategoryRepository categories, BookRepository books, PasswordEncoder encoder,
                           @Value("${app.seed.enabled:true}") boolean seedEnabled,
                           @Value("${app.seed.admin-password:}") String adminPassword,
                           @Value("${app.seed.reader-password:}") String readerPassword) {
        this.users = users; this.categories = categories; this.books = books; this.encoder = encoder;
        this.seedEnabled = seedEnabled; this.adminPassword = adminPassword; this.readerPassword = readerPassword;
    }
    @Override @Transactional
    public void run(String... args) {
        if (!seedEnabled) return;
        seedAccount("admin", "系统管理员", "admin@example.local", Role.ADMIN, adminPassword);
        seedAccount("reader", "演示读者", "reader@example.local", Role.READER, readerPassword);
        Category literature = findOrCreateCategory("文学小说", "中国文学、外国文学与小说作品");
        Category computer = findOrCreateCategory("计算机", "编程、网络、数据库与人工智能");
        Category history = findOrCreateCategory("历史人文", "历史、哲学与社会科学");
        Category science = findOrCreateCategory("科学科普", "自然科学、数学与科普读物");
        addBook("活着", "余华", "9787506365437", "作家出版社", "以朴素克制的文字讲述普通人在时代变迁中的生命韧性。", "文学区 A-03", 5, literature);
        addBook("百年孤独", "加西亚·马尔克斯", "9787544253994", "南海出版公司", "布恩迪亚家族七代人的传奇故事，展现拉丁美洲百年历史缩影。", "文学区 A-12", 3, literature);
        addBook("月亮与六便士", "毛姆", "9787533936020", "浙江文艺出版社", "关于理想、选择与精神自由的经典小说。", "文学区 A-18", 4, literature);
        addBook("Java核心技术·卷I", "凯·霍斯特曼", "9787111547426", "机械工业出版社", "系统讲解Java基础、面向对象、集合、并发与程序设计实践。", "计算机区 C-01", 6, computer);
        addBook("Spring Boot实战", "Craig Walls", "9787115433145", "人民邮电出版社", "通过示例介绍Spring Boot自动配置、Web应用与数据访问。", "计算机区 C-06", 4, computer);
        addBook("计算机网络：自顶向下方法", "James F. Kurose", "9787111599715", "机械工业出版社", "以应用层为起点，逐层介绍网络协议与互联网工作原理。", "计算机区 C-09", 5, computer);
        addBook("数据库系统概念", "Abraham Silberschatz", "9787111581819", "机械工业出版社", "涵盖关系模型、SQL、事务、并发控制和数据库设计。", "计算机区 C-15", 4, computer);
        addBook("人类简史", "尤瓦尔·赫拉利", "9787508647357", "中信出版社", "从认知革命、农业革命到科学革命，重新审视人类发展。", "历史区 H-02", 3, history);
        addBook("中国哲学简史", "冯友兰", "9787301215692", "北京大学出版社", "简明梳理中国哲学主要流派及其思想发展。", "历史区 H-08", 4, history);
        addBook("时间简史", "史蒂芬·霍金", "9787535732309", "湖南科学技术出版社", "以通俗语言介绍宇宙、黑洞、时间与空间的基本问题。", "科学区 S-05", 3, science);
        addBook("昆虫记", "法布尔", "9787544756882", "译林出版社", "以细致观察记录昆虫世界，兼具科学价值与文学趣味。", "科学区 S-11", 2, science);
        addBook("数学之美", "吴军", "9787115282828", "人民邮电出版社", "用直观案例介绍数学在自然语言处理和信息检索中的应用。", "科学区 S-16", 4, science);
        addBook("罪与罚", "陀思妥耶夫斯基", "9787532763702", "上海译文出版社", "围绕拉斯柯尔尼科夫犯罪前后的心理变化，探讨道德、自由与救赎。", "文学区 A-21", 4, literature);
        addBook("白痴", "陀思妥耶夫斯基", "9787532763719", "上海译文出版社", "通过梅诗金公爵的善良与纯真，呈现复杂社会关系中的人性冲突。", "文学区 A-22", 3, literature);
        addBook("无人生还", "阿加莎·克里斯蒂", "9787513312929", "新星出版社", "十位陌生人受邀来到孤岛，在童谣暗示下展开经典本格推理故事。", "文学区 A-23", 5, literature);
        addBook("地下室手记", "陀思妥耶夫斯基", "9787100221306", "商务印书馆", "以地下室人的独白和回忆剖析自由意志、理性与人的内心矛盾。", "文学区 A-24", 3, literature);
        addBook("卡拉马佐夫兄弟", "陀思妥耶夫斯基", "9787020071586", "人民文学出版社", "围绕卡拉马佐夫一家的冲突，深入讨论信仰、责任与人生选择。", "文学区 A-25", 4, literature);
        addBook("克莱因壶", "冈岛二人", "9787122346032", "化学工业出版社", "以虚拟现实游戏为舞台，在层层反转中追问现实与虚幻的边界。", "文学区 A-26", 3, literature);
        log.info("馆藏初始化检查完成，当前共 {} 种图书", books.count());
    }
    private void seedAccount(String username, String name, String email, Role role, String rawPassword) {
        if (users.existsByUsername(username)) return;
        if (!StringUtils.hasText(rawPassword)) { log.warn("未设置{}的初始密码环境变量，跳过该演示账户", username); return; }
        UserAccount account = new UserAccount(); account.setUsername(username); account.setDisplayName(name); account.setEmail(email);
        account.setRole(role); account.setPassword(encoder.encode(rawPassword)); users.save(account);
    }
    private Category findOrCreateCategory(String name, String description) {
        return categories.findByName(name).orElseGet(() -> categories.save(new Category(name, description)));
    }
    private void addBook(String title, String author, String isbn, String publisher, String description, String shelf, int copies, Category category) {
        // AI辅助：按ISBN幂等补充馆藏，重启不会覆盖已有库存或借阅数据。
        if (books.existsByIsbn(isbn)) return;
        Book book = new Book(); book.setTitle(title); book.setAuthor(author); book.setIsbn(isbn); book.setPublisher(publisher);
        book.setDescription(description); book.setShelfLocation(shelf); book.setTotalCopies(copies); book.setAvailableCopies(copies);
        book.setCategory(category); book.setActive(true); books.save(book);
    }
}
