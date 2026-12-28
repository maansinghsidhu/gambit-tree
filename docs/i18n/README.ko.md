# 문서 — GambitTree (한국어)

**GambitTree** (`com.northfield.gambittree`)는 네이티브 Kotlin, Jetpack Compose, Material 3, Room 및 커스텀 Compose `Canvas` 그래픽으로 구축된 정교한 오프라인 우선 체스 오프닝 레퍼토리 스튜디오입니다.

## 주요 기능
- **분할 화면 보드 및 접이식 변화 트리**: 핀치 줌 가능한 접이식 PGN 트리(`VariationTreeCanvas`)와 결합된 드래그 및 탭 대화형 벡터 체스보드.
- **순수 Kotlin 체스 및 PGN 엔진**: 완전한 합법수 검증, FEN 파싱, 중첩 RAV `( ... )` PGN 가져오기/내보내기, NAG 주석(`!`, `?`, `!!`, `!?`), 전술 화살표 그리기 및 결정론적 64비트 Zobrist 트랜스포지션 감지.
- **SM-2 간격 반복 라인 트레이너**: 자동 상대방 응수, 힌트, 연속 학습일 추적 및 간격 스케줄링을 통해 만기된 백 또는 흑 라인 훈련.
- **안드로이드 공유 타겟 및 Glance 위젯**: 안드로이드 공유 시트를 통해 다른 앱에서 `.pgn` 파일이나 PGN 텍스트를 직접 수신하며, 1탭으로 매일 훈련할 수 있는 Jetpack Glance 홈 화면 위젯 제공.
- **Pro 기능 (Google Play Billing v8)**:
  - 무제한 레퍼토리 북 및 트랜스포지션 매트릭스가 포함된 전체 변화 정확도 히트맵
  - **Gemini 2.5 Flash**(`com.google.firebase:firebase-ai`) 전략적 폰 브레이크 및 사이드라인 함정 주석 생성기 (결정론적 오프라인 포지션 휴리스틱 폴백 포함)
  - 브랜드화된 PDF 오프닝 학습 소책자 및 다중 챕터 PGN/CSV ZIP 내보내기
  - Google Credential Manager + 테넌트 격리 Firebase Auth + 명명된 Cloud Firestore를 통한 선택적 다중 기기 클라우드 백업.

## 소스 코드에서 빌드하기
```bash
./gradlew spotlessCheck detekt lintDebug testDebugUnitTest
./gradlew assembleDebug
```

## 개인정보 보호
코어 레퍼토리 편집, PGN 파싱, SM-2 간격 반복 훈련은 광고 및 필수 로그인 없이 기기에서 100% 오프라인으로 작동합니다. [PRIVACY_POLICY.ko.md](PRIVACY_POLICY.ko.md)를 참조하세요.
