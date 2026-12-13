package com.longwt.library;

import com.longwt.library.dto.BookForm;
import com.longwt.library.entity.Book;
import com.longwt.library.entity.Category;
import com.longwt.library.repository.CategoryRepository;
import com.longwt.library.service.BookService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class BookServiceTest {
    @Autowired BookService books;
    @Autowired CategoryRepository categories;

    @Test
    void newBookAvailabilityEqualsTotalAndEditPreservesBorrowedCount() {
        Category category = categories.save(new Category("馆藏测试", "测试分类"));
        BookForm form = new BookForm();
        form.setTitle("馆藏数量测试"); form.setAuthor("测试作者"); form.setIsbn("BOOK-SERVICE-001");
        form.setPublisher("测试出版社"); form.setDescription("验证新增与编辑时的馆藏数量计算");
        form.setShelfLocation("T-01"); form.setTotalCopies(2); form.setCategoryId(category.getId()); form.setActive(true);
        Book saved = books.save(form);
        assertEquals(2, saved.getTotalCopies());
        assertEquals(2, saved.getAvailableCopies());

        saved.setAvailableCopies(1);
        form.setId(saved.getId()); form.setTotalCopies(4);
        Book edited = books.save(form);
        assertEquals(4, edited.getTotalCopies());
        assertEquals(3, edited.getAvailableCopies());
    }
}
