package com.agrimarket.agrimarket.config;


import com.agrimarket.agrimarket.entity.Category;
import com.agrimarket.agrimarket.repository.CategoryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private CategoryRepository categoryRepository;

    @Override
    public void run(String... args) throws Exception {
        if (categoryRepository.count() == 0) {
            initializeCategories();
        }
    }

    private void initializeCategories() {
        Category[] categories = {
                new Category("Fruits", "Fresh seasonal fruits"),
                new Category("Vegetables", "Farm fresh vegetables"),
                new Category("Grains & Cereals", "Rice, wheat, and other grains"),
                new Category("Pulses & Legumes", "Lentils, beans, and peas"),
                new Category("Herbs & Spices", "Fresh herbs and aromatic spices"),
                new Category("Dairy Products", "Fresh milk, cheese, and dairy"),
                new Category("Nuts & Seeds", "Almonds, cashews, and seeds"),
                new Category("Flowers", "Fresh flowers and ornamental plants"),
                new Category("Others", "Other farm products")
        };

        for (int i = 0; i < categories.length; i++) {
            categories[i].setDisplayOrder(i + 1);
            categoryRepository.save(categories[i]);
        }
    }
}
