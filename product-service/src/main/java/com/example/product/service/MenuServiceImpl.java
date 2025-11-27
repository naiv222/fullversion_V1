package com.example.product.service;

import com.example.product.dto.MenuDetailDto;
import com.example.product.model.Menu;
import com.example.product.model.Nutrition;
import com.example.product.model.OptionMaster;
import com.example.product.model.Recipe;
import com.example.product.repository.MenuRepository;
import com.example.product.repository.NutritionRepository;
import com.example.product.repository.OptionMasterRepository;
import com.example.product.repository.RecipeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class MenuServiceImpl implements MenuService {

    private final MenuRepository menuRepository;
    private final NutritionRepository nutritionRepository;
    private final RecipeRepository recipeRepository;
    private final OptionMasterRepository optionMasterRepository;

    // 전체 메뉴 조회
    @Override
    public List<Menu> getAllMenus() {
        return menuRepository.findAll();
    }
    // 전체 메뉴 조
    @Override
    public MenuDetailDto getMenuDetail(String menuCode) {
        // 메뉴 기본 정보
        Menu menu = menuRepository.findById(menuCode)
                .orElseThrow(() -> new IllegalArgumentException("메뉴를 찾을 수 없습니다." + menuCode));

        // 영양 정보
        Nutrition nutrition = nutritionRepository.findById(menuCode).orElse(null);

        //레시피
        List<Recipe> recipes = recipeRepository.findByMenuCode(menuCode);

        // 옵션 목록
        List<OptionMaster> options = optionMasterRepository.findByMenuCode(menuCode);

        //DTO 반환
        return MenuDetailDto.builder()
                .menuCode(menu.getMenuCode())
                .menuName(menu.getMenuName())
                .category(menu.getCategory())
                .basePrice(menu.getBasePrice())
                .baseVolume(menu.getBaseVolume())
                .allergyInfo(menu.getAllergyInfo())
                .description(menu.getDescription())
                .createTime(menu.getCreateTime())

                // nutrition DTO 매핑
                .nutrition(nutrition != null ? MenuDetailDto.NutritionDto.builder()
                        .calories(nutrition.getCalories())
                        .sodium(nutrition.getSodium())
                        .carbs(nutrition.getCarbs())
                        .sugars(nutrition.getSugars())
                        .protein(nutrition.getProtein())
                        .fat(nutrition.getFat())
                        .saturatedFat(nutrition.getSaturatedFat())
                        .caffeine(nutrition.getCaffeine())
                        .build() : null)

                // recipe DTO 리스트 매핑
                .recipeList(recipes.stream()
                        .map(r -> MenuDetailDto.RecipeDto.builder()
                                .ingredientName(r.getMaterialMaster().getIngredientName())
                                .ingredientCategory(r.getIngredientCategory())
                                .requiredQuantity(r.getRequiredQuantity())
                                .unit(r.getUnit())
                                .build())
                        .collect(Collectors.toList()))

                // option DTO 리스트 매핑
                .optionList(options.stream()
                        .map(o -> MenuDetailDto.OptionDto.builder()
                                .optionId(o.getOptionId())
                                .optionGroupName(o.getOptionGroupName())
                                .optionName(o.getOptionName())
                                .defaultPrice(o.getDefaultPrice())
                                .build())
                        .collect(Collectors.toList()))

                .build();
    }

    @Override
    public Menu createMenu(Menu menu) {
        return menuRepository.save(menu);
    }

    @Override
    public Menu updateMenu(String menuCode, Menu menu) {
        Menu existing = menuRepository.findById(menuCode)
                .orElseThrow(() -> new IllegalArgumentException("메뉴를 찾을 수 없습니다: " + menuCode));

        existing.setMenuName(menu.getMenuName());
        existing.setCategory(menu.getCategory());
        existing.setBasePrice(menu.getBasePrice());
        existing.setBaseVolume(menu.getBaseVolume());
        existing.setAllergyInfo(menu.getAllergyInfo());
        existing.setDescription(menu.getDescription());
        existing.setCreateTime(menu.getCreateTime());

        return menuRepository.save(existing);
    }

    @Override
    public void deleteMenu(String menuCode) {
        menuRepository.deleteById(menuCode);
    }
}
