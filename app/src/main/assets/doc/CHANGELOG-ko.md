******

### 릴리스 기록

******

# v1.0.0

###### 2026/08/31

* `기능` 리소스 안전 `OPTIONS_API_VERSION=4` 추가: 기본 16000000 픽셀 및 256 MiB 추가 작업 메모리 예산을 설정할 수 있고 OOM 전에 세부 정보가 있는 형식화 예외로 실패합니다; 결과는 계산된 최대 메모리를 보고하며 명시적 취소 또는 호스트 스크립트 중지가 활성 네이티브 작업을 중단합니다
* `기능` 색상을 정확히 처리하는 `OPTIONS_API_VERSION=3` 입출력을 추가했습니다: 일반, 하드웨어 및 광색역 Bitmap을 sRGB로 정규화하고, `preserveAlpha`가 tRNS 또는 불투명 출력을 제어하며, 새로운 FileDescriptor 진입점이 전체 인코딩 바이트 배열을 만들지 않고 PNG를 스트리밍합니다
* `기능` 계약 버전 1 검색을 지원하는 AutoJs6용 독립 libimagequant 2.17.0 및 libpng 1.6.49 네이티브 런타임 플러그인 출시
* `기능` arm64-v8a, armeabi-v7a, x86 및 x86_64용 단일 ABI APK와 ABI마다 c++_static으로 빌드한 자체 포함 libpngquant_bridge.so 하나씩을 포함하는 universal APK 추가
* `기능` 현지화된 메타데이터와 완전한 GPLv3, 업스트림 라이선스, 대응 소스 제공 및 재현 가능한 빌드 자료 포함
* `수정` stride 인식 입력 행, 반환값과 크기 검사, libpng longjmp용 순수 C 경계 및 Java 예외 변환으로 JNI 브리지 강화
* `개선` 4개 ABI JNI 회귀 범위, 안정적인 팔레트 및 픽셀 골든, 잘못된 레이아웃의 결정적 퍼즈 테스트, `BUILD-SOURCE.md`와 대조하는 클린 재빌드 런타임 ELF 지문 검증을 추가했습니다
* `개선` 계약 메타데이터, ABI, ELF 아키텍처, NDK 출처, JNI 내보내기, 정적 종속성 및 라이선스 자산을 위한 JVM 및 APK 검사 추가
* `개선` Release APK 파일 이름에 버전, ABI 변형 및 CRC32 다이제스트 추가
