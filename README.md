# MobWith Android SDK
MobWith SDK 를 이용하여 광고를 노출하는 방법을 제공하고 있습니다.  


## 최신 버전 및 변경사항
- 최신버전 : 1.0.123
- 변경사항
  - 네이티브 광고에서 광고 뷰가 그려지지 않았는데 로드 성공으로 처리되던 문제 수정
  - HybridBannerBridge OOM 버그 수정
  - HybridBannerBridge 광고 슬롯 탐색 로직 수정
  - 내부 리소스 최적화로 SDK 라이브러리(AAR) 용량 감소 (5.2MB → 3.3MB)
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