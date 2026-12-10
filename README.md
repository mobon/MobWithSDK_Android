# MobWith Android SDK
MobWith SDK 를 이용하여 광고를 노출하는 방법을 제공하고 있습니다.  


## 최신 버전 및 변경사항
- 최신버전 : 1.0.126
- 변경사항
  - 광고 ID(ADID) 저장 및 갱신 로직 수정
  - 구글 광고 초기화 및 로드 로직 수정
  - 스플래시 광고 onSplashAdFailToReceived 로직 수정
  - 전면 광고(InterstitialAdActivity)와 리워드 광고(RewardVideoAdActivity) 화면을 세로로 고정
<br>

## 개발환경
- 최소 SDK Version : Android 23
- Compile SDK : Android 34
- Build Tool : Android Studio 
- androidX 권장
 
## MobWith SDK Guide
자세한 사용법은 아래 링크의 가이드를 참고해주세요.  
https://mobon.github.io/MobwithSDK/#/

## 주의 사항

- Proguard를 적용하는 경우 proguard configuration 파일 수정이 필요합니다.  
  자세한 구현 내용은 샘플 프로젝트의 `proguard.cfg ` 파일 또는 [proguard-rules.pro](/app/proguard-rules.pro) 참고해 주세요.