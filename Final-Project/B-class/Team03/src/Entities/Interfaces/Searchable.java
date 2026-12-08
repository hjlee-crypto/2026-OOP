package Entities.Interfaces;

// 검색어 일치 여부를 확인하는 인터페이스
public interface Searchable {

    boolean matches(String keyword);
}