# 팀원별 AI 활용 및 코드 검토·수정 내역

| 파일 | 담당 | 사용 도구 | 활용 수준 |
| --- | --- | --- | --- |
| [`AI-log-A-김예찬.md`](AI-log-A-김예찬.md) | A 항공권 검색 · 항공권 선택 (2271142) | OpenAI Codex | 4단계 |
| [`AI-log-B-남상현.md`](AI-log-B-남상현.md) | B 승객 정보 · 좌석 선택 (2293046) | Google Gemini | 4단계 |
| [`AI-log-C-나경민.md`](AI-log-C-나경민.md) | C 결제 · 예약 완료 · 내 예약, 통합 (2271013) | Claude | 4단계 |

각 파일 목차: 담당 파트와 클래스 · 주요 활용 내용 · 주요 프롬프트 · AI 생성 코드 검토·수정 내역 · 직접 결정한 객체지향 설계 · 기능 테스트 · 기여 요약

## 최종 통합에서 바뀐 사항

각 파일은 담당자가 자기 파트를 작업한 시점의 기록이다. 이후 통합 담당(C 나경민)이 최종 통합과 설계 개선(README 7장)을 진행하면서 아래 내용을 수정했다. 수정 이유는 [`AI-log-C-나경민.md`](AI-log-C-나경민.md) 7절에 정리했다.

| 파트 | 작업 시점 기록 | 최종 코드 |
| --- | --- | --- |
| A | 임박 예약 할증 (출발 168·72·24시간 이내 2만·5만·10만 원 가산) | 비율 할인 (7일 5%, 72시간 10%, 24시간 20%), `FareCalculator.lastMinuteDiscountRate()` |
| A | 시간대 필터·정렬을 콤보박스 선택값으로 분기 | `TimeFilter`, `FlightSort` enum이 판단 (`matches()`, `comparator()`) |
| A | 만 나이 계산기의 국내선 판단식 | `Route.isDomestic()` 사용 |
| A | 왕복 조합 검사를 `SearchPage`에서 수행 | `SearchResult.outboundOptions()`, `hasOptions()`로 이동 |
| A | 화면 통합 테스트(기본 결제 화면 기준), 자동 테스트 57개 | 최종 결제 화면 기준 `FlowTest`로 재작성, 자동 테스트 68개 |
| B | 시연용 예시 입력 버튼 제거 | 발표 시연 시간 단축을 위해 유지 |
| B | `SeatPage` 내부 클래스 `SegmentPanel`, `SeatButton` | `SegmentView`(내부 클래스), `SeatMapPanel`·`SeatButton`(별도 파일)로 분리 |
| B | 비상구석 표시를 좌석 종류로 판단 | `seat.getExtraFee() > 0`으로 판단 (다형성) |
| B | 승객 정보 비교 | `Passenger.hasSameInfoAs()`로 이동 |
| C | 탑승권 창, 예약번호 검색 | 제거 |
