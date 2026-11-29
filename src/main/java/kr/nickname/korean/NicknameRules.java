package kr.nickname.korean;

public final class NicknameRules {
    private NicknameRules() {}

    public static boolean isValid(String nickname) {
        if (nickname == null) return false;
        int length = nickname.codePointCount(0, nickname.length());
        if (length < 1 || length > 16) return false;
        return nickname.codePoints().noneMatch(Character::isISOControl);
    }
}
