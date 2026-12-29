package com.back.standard.ut;

public class Util {
    // 리플렉션(Reflection) API를 사용해 객체의 private 필드 값을 강제로 변경(주입)하는 유틸리티 메서드
    public static class reflection {
        public static void setField(Object obj, String fieldName, Object value) {
            try {
                // 전달받은 설꼐도에서 동일한 필드 가져오기
                var field = obj.getClass().getDeclaredField(fieldName);
                // 캡슐화 일시 해제
                field.setAccessible(true);
                // 신규 값 덮어씌우기
                field.set(obj, value);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }
    }
}
