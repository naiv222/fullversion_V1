package com.example.product.service;

import com.example.product.dto.MenuDetailDto;
import com.example.product.model.Menu;

import java.util.List;

public interface MenuService {

    // 전체 메뉴 조회
    List<Menu> getAllMenus();

    // 메뉴 상세 조회 (영양+레시피+옵션 포함)
    MenuDetailDto getMenuDetail(String menuCode);

    // 메뉴 등록 (관리자용)
    Menu createMenu(Menu menu);

    // 메뉴 수정 (관리자용)
    Menu updateMenu(String menuCode, Menu menu);

    // 메뉴 삭제 (관리자용)
    void deleteMenu(String menuCode);
}
