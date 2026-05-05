package com.finance.tracker.category;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class CategorySeeder implements CommandLineRunner {

    private final CategoryRepository categoryRepository;

    @Override
    public void run(String... args) {
        if (categoryRepository.count() == 0) {
            List<Category> defaults = List.of(
                new Category("餐饮", "Food", CategoryType.EXPENSE, "food", true),
                new Category("交通", "Transport", CategoryType.EXPENSE, "transport", true),
                new Category("住房", "Housing", CategoryType.EXPENSE, "housing", true),
                new Category("娱乐", "Entertainment", CategoryType.EXPENSE, "entertainment", true),
                new Category("购物", "Shopping", CategoryType.EXPENSE, "shopping", true),
                new Category("医疗", "Medical", CategoryType.EXPENSE, "medical", true),
                new Category("教育", "Education", CategoryType.EXPENSE, "education", true),
                new Category("公用事业", "Utilities", CategoryType.EXPENSE, "utilities", true),
                new Category("其他支出", "Other Expense", CategoryType.EXPENSE, "other-expense", true),
                new Category("工资", "Salary", CategoryType.INCOME, "salary", true),
                new Category("投资", "Investment", CategoryType.INCOME, "investment", true),
                new Category("自由职业", "Freelance", CategoryType.INCOME, "freelance", true),
                new Category("其他收入", "Other Income", CategoryType.INCOME, "other-income", true)
            );
            categoryRepository.saveAll(defaults);
            log.info("Seeded {} default categories", defaults.size());
        }
    }
}
