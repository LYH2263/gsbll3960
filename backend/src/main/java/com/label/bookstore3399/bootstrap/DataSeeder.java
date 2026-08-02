package com.label.bookstore3399.bootstrap;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.label.bookstore3399.mapper.CategoryMapper;
import com.label.bookstore3399.mapper.CookingStepMapper;
import com.label.bookstore3399.mapper.DishIngredientMapper;
import com.label.bookstore3399.mapper.DishMapper;
import com.label.bookstore3399.mapper.DishTagMapper;
import com.label.bookstore3399.mapper.IngredientMapper;
import com.label.bookstore3399.mapper.PurchaseNoteMapper;
import com.label.bookstore3399.mapper.TagMapper;
import com.label.bookstore3399.mapper.UserMapper;
import com.label.bookstore3399.model.Category;
import com.label.bookstore3399.model.CookingStep;
import com.label.bookstore3399.model.Dish;
import com.label.bookstore3399.model.DishIngredient;
import com.label.bookstore3399.model.DishTag;
import com.label.bookstore3399.model.Ingredient;
import com.label.bookstore3399.model.PurchaseNote;
import com.label.bookstore3399.model.Role;
import com.label.bookstore3399.model.Tag;
import com.label.bookstore3399.model.User;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Slf4j
@Component
public class DataSeeder implements CommandLineRunner {

    private final UserMapper userMapper;
    private final CategoryMapper categoryMapper;
    private final TagMapper tagMapper;
    private final IngredientMapper ingredientMapper;
    private final DishMapper dishMapper;
    private final DishTagMapper dishTagMapper;
    private final DishIngredientMapper dishIngredientMapper;
    private final CookingStepMapper cookingStepMapper;
    private final PurchaseNoteMapper purchaseNoteMapper;
    private final PasswordEncoder passwordEncoder;

    public DataSeeder(UserMapper userMapper,
                      CategoryMapper categoryMapper,
                      TagMapper tagMapper,
                      IngredientMapper ingredientMapper,
                      DishMapper dishMapper,
                      DishTagMapper dishTagMapper,
                      DishIngredientMapper dishIngredientMapper,
                      CookingStepMapper cookingStepMapper,
                      PurchaseNoteMapper purchaseNoteMapper,
                      PasswordEncoder passwordEncoder) {
        this.userMapper = userMapper;
        this.categoryMapper = categoryMapper;
        this.tagMapper = tagMapper;
        this.ingredientMapper = ingredientMapper;
        this.dishMapper = dishMapper;
        this.dishTagMapper = dishTagMapper;
        this.dishIngredientMapper = dishIngredientMapper;
        this.cookingStepMapper = cookingStepMapper;
        this.purchaseNoteMapper = purchaseNoteMapper;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        User admin = ensureUser("admin@loveat.com", "系统管理员", Role.ADMIN);
        User demo = ensureUser("demo@loveat.com", "小厨同学", Role.USER);
        ensureUser("13800138000", "手机用户", Role.USER);

        seedCategories(demo.getId());
        seedTags(demo.getId());
        seedIngredients();
        seedDishes(demo.getId());
        seedPurchaseNotes(demo.getId());

        log.info("LovEat seed completed. admin={}, demo={}", admin.getAccount(), demo.getAccount());
    }

    private User ensureUser(String account, String nickname, Role role) {
        User existed = userMapper.selectOne(new LambdaQueryWrapper<User>()
                .eq(User::getAccount, account)
                .last("limit 1"));
        if (existed != null) {
            return existed;
        }

        User user = new User();
        user.setAccount(account);
        user.setNickname(nickname);
        user.setPasswordHash(passwordEncoder.encode("123456"));
        user.setRole(role);
        user.setAvatarUrl("https://images.unsplash.com/photo-1527980965255-d3b416303d12?auto=format&fit=crop&w=200&q=80");
        user.setTastePreferences("不吃香菜,偏微辣");
        userMapper.insert(user);
        return user;
    }

    private void seedCategories(Long userId) {
        Long count = categoryMapper.selectCount(new LambdaQueryWrapper<Category>().eq(Category::getUserId, userId));
        if (count != null && count > 0) {
            return;
        }

        for (String name : List.of("家常菜", "早餐", "快手菜", "低脂餐", "川菜")) {
            Category category = new Category();
            category.setUserId(userId);
            category.setName(name);
            categoryMapper.insert(category);
        }
    }

    private void seedTags(Long userId) {
        Long count = tagMapper.selectCount(new LambdaQueryWrapper<Tag>().eq(Tag::getUserId, userId));
        if (count != null && count > 0) {
            return;
        }

        for (String name : List.of("辣", "素食", "高蛋白", "10分钟内", "下饭")) {
            Tag tag = new Tag();
            tag.setUserId(userId);
            tag.setName(name);
            tagMapper.insert(tag);
        }
    }

    private void seedIngredients() {
        Long count = ingredientMapper.selectCount(new LambdaQueryWrapper<Ingredient>());
        if (count != null && count > 0) {
            return;
        }

        saveIngredient("西红柿", "个", "颜色均匀、蒂部圆润，轻捏有弹性。", true);
        saveIngredient("鸡蛋", "个", "蛋壳完整无裂纹，摇晃无明显晃动感。", true);
        saveIngredient("米饭", "碗", "选新米，颗粒完整，闻起来无霉味。", true);
        saveIngredient("牛肉", "克", "纹理细腻、颜色鲜红，按压回弹快。", true);
        saveIngredient("生菜", "棵", "叶片挺括、无黄叶，根部洁白。", true);
        saveIngredient("蒜末", "克", "蒜瓣饱满紧实，外皮干燥。", true);
        saveIngredient("食用油", "毫升", "优先选择日期新、避光保存产品。", true);
        saveIngredient("盐", "克", "关注是否结块，包装密封完整。", true);
        saveIngredient("生抽", "毫升", "优选酿造酱油，查看氨基酸态氮指标。", true);
    }

    private void seedDishes(Long userId) {
        Long count = dishMapper.selectCount(new LambdaQueryWrapper<Dish>().eq(Dish::getUserId, userId));
        if (count != null && count > 0) {
            return;
        }

        Map<String, Long> categoryMap = categoryMapper.selectList(new LambdaQueryWrapper<Category>()
                        .eq(Category::getUserId, userId))
                .stream()
                .collect(Collectors.toMap(Category::getName, Category::getId, (a, b) -> a));

        Map<String, Long> tagMap = tagMapper.selectList(new LambdaQueryWrapper<Tag>()
                        .eq(Tag::getUserId, userId))
                .stream()
                .collect(Collectors.toMap(Tag::getName, Tag::getId, (a, b) -> a));

        Map<String, Ingredient> ingredientMap = ingredientMapper.selectList(new LambdaQueryWrapper<Ingredient>())
                .stream()
                .collect(Collectors.toMap(Ingredient::getName, Function.identity(), (a, b) -> a));

        Dish tomatoEgg = new Dish();
        tomatoEgg.setUserId(userId);
        tomatoEgg.setCategoryId(categoryMap.get("家常菜"));
        tomatoEgg.setName("番茄炒蛋");
        tomatoEgg.setDescription("酸甜开胃，简单快手的国民家常菜。");
        tomatoEgg.setImageUrl("https://images.unsplash.com/photo-1512621776951-a57141f2eefd?auto=format&fit=crop&w=900&q=80");
        tomatoEgg.setFlavorProfile("酸甜,微咸");
        tomatoEgg.setDifficultyLevel(2);
        tomatoEgg.setEstimatedMinutes(15);
        dishMapper.insert(tomatoEgg);

        addDishTag(tomatoEgg.getId(), tagMap.get("下饭"));
        addDishTag(tomatoEgg.getId(), tagMap.get("10分钟内"));

        addDishIngredient(tomatoEgg.getId(), ingredientMap.get("西红柿").getId(), new BigDecimal("2"), "个");
        addDishIngredient(tomatoEgg.getId(), ingredientMap.get("鸡蛋").getId(), new BigDecimal("3"), "个");
        addDishIngredient(tomatoEgg.getId(), ingredientMap.get("食用油").getId(), new BigDecimal("10"), "毫升");
        addDishIngredient(tomatoEgg.getId(), ingredientMap.get("盐").getId(), new BigDecimal("3"), "克");

        addCookingStep(tomatoEgg.getId(), 1, "番茄切块，鸡蛋打散并加少许盐。", "https://images.unsplash.com/photo-1547592166-23ac45744acd?auto=format&fit=crop&w=900&q=80");
        addCookingStep(tomatoEgg.getId(), 2, "热锅凉油，先炒鸡蛋至凝固后盛出。", null);
        addCookingStep(tomatoEgg.getId(), 3, "番茄入锅炒出汁后回锅鸡蛋翻匀，调味出锅。", null);

        Dish beefRice = new Dish();
        beefRice.setUserId(userId);
        beefRice.setCategoryId(categoryMap.get("快手菜"));
        beefRice.setName("蒜香牛肉饭");
        beefRice.setDescription("高蛋白快手主食，工作日晚餐首选。");
        beefRice.setImageUrl("https://images.unsplash.com/photo-1504674900247-0877df9cc836?auto=format&fit=crop&w=900&q=80");
        beefRice.setFlavorProfile("咸香,蒜香");
        beefRice.setDifficultyLevel(3);
        beefRice.setEstimatedMinutes(20);
        dishMapper.insert(beefRice);

        addDishTag(beefRice.getId(), tagMap.get("高蛋白"));
        addDishTag(beefRice.getId(), tagMap.get("下饭"));

        addDishIngredient(beefRice.getId(), ingredientMap.get("牛肉").getId(), new BigDecimal("250"), "克");
        addDishIngredient(beefRice.getId(), ingredientMap.get("米饭").getId(), new BigDecimal("2"), "碗");
        addDishIngredient(beefRice.getId(), ingredientMap.get("蒜末").getId(), new BigDecimal("15"), "克");
        addDishIngredient(beefRice.getId(), ingredientMap.get("生抽").getId(), new BigDecimal("20"), "毫升");

        addCookingStep(beefRice.getId(), 1, "牛肉切片后用生抽简单抓匀腌制5分钟。", null);
        addCookingStep(beefRice.getId(), 2, "锅中爆香蒜末，加入牛肉大火快炒。", null);
        addCookingStep(beefRice.getId(), 3, "牛肉断生后装盘，搭配热米饭即可。", null);
    }

    private void seedPurchaseNotes(Long userId) {
        Long count = purchaseNoteMapper.selectCount(new LambdaQueryWrapper<PurchaseNote>()
                .eq(PurchaseNote::getUserId, userId));
        if (count != null && count > 0) {
            return;
        }

        Map<String, Ingredient> ingredientMap = ingredientMapper.selectList(new LambdaQueryWrapper<Ingredient>())
                .stream()
                .collect(Collectors.toMap(Ingredient::getName, Function.identity(), (a, b) -> a));

        savePurchaseNote(userId, ingredientMap.get("西红柿").getId(), new BigDecimal("3.50"), "社区生鲜店", "雨后到货新鲜，挑偏硬一点更耐放");
        savePurchaseNote(userId, ingredientMap.get("牛肉").getId(), new BigDecimal("42.00"), "超市冷鲜区", "优先买吊龙或里脊，适合快炒");
        savePurchaseNote(userId, ingredientMap.get("鸡蛋").getId(), new BigDecimal("0.90"), "农贸市场", "中等大小更划算，回家后冷藏保存");
    }

    private void saveIngredient(String name, String unit, String advice, boolean isSystem) {
        Ingredient ingredient = new Ingredient();
        ingredient.setName(name);
        ingredient.setDefaultUnit(unit);
        ingredient.setBuyingAdvice(advice);
        ingredient.setSystemFlag(isSystem);
        ingredientMapper.insert(ingredient);
    }

    private void addDishTag(Long dishId, Long tagId) {
        if (tagId == null) {
            return;
        }
        DishTag dishTag = new DishTag();
        dishTag.setDishId(dishId);
        dishTag.setTagId(tagId);
        dishTagMapper.insert(dishTag);
    }

    private void addDishIngredient(Long dishId, Long ingredientId, BigDecimal quantityValue, String quantityUnit) {
        DishIngredient relation = new DishIngredient();
        relation.setDishId(dishId);
        relation.setIngredientId(ingredientId);
        relation.setQuantityValue(quantityValue);
        relation.setQuantityUnit(quantityUnit);
        dishIngredientMapper.insert(relation);
    }

    private void addCookingStep(Long dishId, int stepNo, String content, String imageUrl) {
        CookingStep step = new CookingStep();
        step.setDishId(dishId);
        step.setStepNo(stepNo);
        step.setContent(content);
        step.setImageUrl(imageUrl);
        cookingStepMapper.insert(step);
    }

    private void savePurchaseNote(Long userId,
                                  Long ingredientId,
                                  BigDecimal unitPrice,
                                  String location,
                                  String tips) {
        PurchaseNote note = new PurchaseNote();
        note.setUserId(userId);
        note.setIngredientId(ingredientId);
        note.setUnitPrice(unitPrice);
        note.setPurchaseLocation(location);
        note.setTips(tips);
        purchaseNoteMapper.insert(note);
    }
}
