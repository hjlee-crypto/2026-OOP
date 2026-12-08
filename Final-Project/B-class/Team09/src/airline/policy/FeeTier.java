package airline.policy;

import java.time.Duration;

/**
 * 취소 수수료 기준표의 한 줄 (변경되지 않는 값 객체).
 * 화면에서 "출발 7일 전까지 → 수수료 없음" 같은 표를 그릴 때 사용한다.
 *
 * @param minTimeBefore 출발까지 이 시간 이상 남았으면 이 줄의 수수료율을 적용한다
 * @param feeRate       운임 대비 수수료율 (0.0 ~ 1.0)
 */
public record FeeTier(Duration minTimeBefore, double feeRate) {

    /** 수수료율을 정수 퍼센트로. 예) 0.1 → 10 */
    public int feeRatePercent() {
        return (int) Math.round(feeRate * 100);
    }
}
