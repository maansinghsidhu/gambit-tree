# 개인정보 처리방침 — GambitTree

**시행일:** 2026년 12월 27일
**개발자:** Northfield Software LTD (Maani Singh)
**지원 이메일:** maanindersinghsidhu@gmail.com
**주소:** 89 Queens Head Road, Birmingham, UK
**공개 정책 URL:** https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#gambit-tree

## 1. 오프라인 우선 아키텍처 및 로컬 데이터
GambitTree는 Android Room 및 DataStore를 사용하여 체스 오프닝 레퍼토리 북, PGN 수순 트리, 신수 노트, SM-2 간격 반복 검토 통계를 기기에 로컬로 저장합니다. 계정을 만들지 않고도 완전히 오프라인에서 레퍼토리를 구축, 가져오기, 내보내기 및 훈련할 수 있습니다.

## 2. 선택적 클라우드 동기화 및 Google 로그인
기기 간에 Pro 레퍼토리를 백업하기 위해 **설정 및 동기화**에서 Google 로그인을 선택하는 경우, GambitTree는 Google Credential Manager 및 Firebase Authentication(`fleet-03-maani` / `gambit-tree-bpjcv` 하위 테넌트 격리)을 사용하여 계정을 인증하고 사용자 범위의 Cloud Firestore 경로(`/users/{uid}/...`) 내에 전송 중 암호화된 레퍼토리 레코드를 저장합니다. 언제든지 동기화를 삭제하거나 중단할 수 있습니다.

## 3. Firebase AI Logic (Gemini 2.5 Flash)
**AI 오프닝 플랜**(Pro)을 탭하면, GambitTree는 Firebase AI Logic을 통해 선택한 체스 FEN 포지션, PGN 분기 수, 사이드 관점만을 Gemini 2.5 Flash에 전송하여 오프닝 플랜, 폰 브레이크 및 함정 경고를 생성합니다. 체스 프롬프트에는 개인 신상 정보가 포함되지 않습니다.

## 4. 인앱 결제 (Google Play Billing)
구독 및 평생 잠금 해제는 Google Play Billing을 통해 안전하게 처리됩니다. Northfield Software LTD는 결제 카드 세부 정보를 수집하거나 저장하지 않습니다.

## 5. 광고 및 타사 추적기
GambitTree에는 **광고 없음**, **광고 SDK 없음**, **행동 분석 추적기 없음**이 적용됩니다.

## 6. 권한
GambitTree는 민감한 런타임 권한(위치, 카메라, 마이크, 연락처 또는 외부 저장소 권한 없음)을 요구하지 않습니다.

## 7. 데이터 삭제 및 연락처
선택적 클라우드 백업 데이터 삭제를 요청하거나 개인정보 관련 질문이 있는 경우 **maanindersinghsidhu@gmail.com**으로 이메일을 보내주세요.
