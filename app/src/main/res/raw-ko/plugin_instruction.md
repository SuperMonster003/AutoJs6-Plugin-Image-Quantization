Image Quantization 플러그인은 AutoJs6 에 PNG 양자화 (손실 압축) 를 추가합니다. 눈으로는 거의 차이가 없도록 하면서 트루컬러 PNG 를 색 수가 적고 크기가 작은 팔레트 PNG 로 변환합니다. pngquant 와 같은 엔진 libimagequant 를 사용하며, 별도의 화면 없이 AutoJs6 가 필요할 때 자동으로 호출합니다.

### 시작하기

1. AutoJs6 플러그인 센터에서 이 플러그인이 활성화되어 있는지 확인합니다.
2. 스크립트에서 `images.quantizeToFile` 또는 `images.quantize` 를 호출하여 PNG 를 압축합니다. 예제는 아래를 참고하세요.

### 스크립트에서 사용하기

이미지를 양자화하여 바로 파일에 쓰고, 실제 품질과 출력 크기를 확인합니다:

```js
let result = images.quantizeToFile("./source.png", "./quantized.png", {
    maxColors: 64,
    maxQuality: 90,
});
console.log(result.quality, result.size);
```

품질을 먼저 확인한 뒤 저장 여부를 정하려면, 인코딩된 바이트를 반환하는 `images.quantize` 를 사용합니다:

```js
let result = images.quantize("./source.png", { maxColors: 128 });
if (result.quality >= 70) {
    files.writeBytes("./quantized.png", result.bytes);
}
```

- `maxColors` 는 팔레트 색 수 (2 - 256), `maxQuality` 와 `minQuality` 는 품질 범위 (0 - 100) 를 설정합니다. 도달할 수 없는 `minQuality` 를 설정하면 예외가 발생합니다.
- `speed` 는 1 - 10 이며, 작을수록 품질이 높지만 시간이 더 걸립니다. `ditheringLevel` 은 0 - 1 이며 디더링 강도를 설정합니다.
- PNG 형식과 100 이 아닌 품질로 `images.save`, `images.compress` 등을 호출할 때도 AutoJs6 는 이 플러그인을 사용합니다. `images.compress` 의 기본값은 PNG, 품질 60 입니다.
- MCP Server, Agent, `plugins.tools` 에서 이 플러그인의 도구 `imagequant_quantize` 를 호출할 수 있으며, 옵션은 `images.quantize` 와 같습니다.

### 요구 사항

- Android 7.0 이상, AutoJs6 6.8.0 이상.
- 플러그인에는 화면과 런처 아이콘이 없으며 추가 권한이 필요하지 않습니다. 읽고 쓰는 이미지 파일은 AutoJs6 가 엽니다.

### 자주 묻는 질문

**플러그인을 업데이트해도 이전 버전이 계속 사용되는 이유**

양자화 엔진은 한 번 불러오면 AutoJs6 프로세스에 남아 있으므로 플러그인을 업데이트해도 사용 중인 버전이 바뀌지 않습니다. AutoJs6 를 완전히 종료한 뒤 다시 시작하면 새 버전이 적용됩니다.

**양자화 시 예외가 발생하는 이유**

흔한 원인은 다음과 같습니다: 이 플러그인이 플러그인 센터에서 꺼져 있거나 AutoJs6 와 호환되지 않음, 이미지가 1600만 픽셀을 넘거나 필요한 메모리가 256 MiB 를 넘음, 색 수로는 도달할 수 없는 `minQuality` 를 설정함. 뒤의 두 경우에는 `maxPixels`, `maxMemoryBytes`, `maxColors` 또는 `minQuality` 를 조정하세요.

모든 옵션과 반환값은 [AutoJs6 문서 > 이미지](https://supermonster003.github.io/AutoJs6-Documentation/#/image) 의 "저장과 압축" 절을, 기타 정보는 [프로젝트 홈페이지](https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization) 를 참고하세요.
