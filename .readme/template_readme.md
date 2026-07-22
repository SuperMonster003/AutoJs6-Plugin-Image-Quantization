<div align="center">

# Image Quantization

{{ text_plugin_synopsis }}

[Releases]({{ repo_url }}/releases) | [Issues]({{ repo_url }}/issues) | [GPLv3]({{ license_url }})

</div>

## {{ h_languages }}

{{ p_languages }}:

{{ placeholder_ul_languages_all_supported }}

## {{ h_introduction }}

{{ p_introduction }}

## {{ h_contract }}

- Application ID: `{{ plugin_application_id }}`
- Plugin ID and engine: `{{ plugin_id }}`
- Variant: `{{ plugin_variant }}`
- Contract version: `{{ plugin_contract_version }}`
- Required host version code: `{{ required_host_version_code }}`
- Native library: `lib{{ native_library_name }}.so`
- Android NDK: `{{ native_ndk_version }}`
- STL: `{{ native_stl }}`
- Runtime probe: `{{ runtime_probe }}`
- Discovery: `org.autojs.plugin.INFO` and `org.autojs.plugin.IMAGE_QUANT`
- Category: `imagequant-runtime`

{{ p_contract }}

## {{ h_abis }}

```text
{{ supported_abis }}
```

{{ p_abis }}

## {{ h_build }}

{{ p_build }}:

```powershell
.\gradlew.bat :app:testDebugUnitTest :app:verifyImageQuantApks
```

Publishable release verification additionally requires ignored `sign.properties`:

```powershell
.\gradlew.bat :app:verifyImageQuantPublishableApks
```

## {{ h_runtime }}

{{ p_runtime }}

## {{ h_release_history }}

{{ placeholder_latest_release_history }}

[CHANGELOG.md]({{ repo_url }}/blob/master/app/src/main/assets/doc/CHANGELOG-{{ language_code }}.md)

## {{ h_license }}

{{ p_license }}

Every APK contains `assets/licenses/imagequant/GPL-3.0.txt`, `libimagequant-COPYRIGHT`, `libpng-LICENSE`, `android-ndk-r26b-llvm-NOTICE`, `SOURCE-OFFER.md`, and `BUILD-SOURCE.md`. The complete corresponding native source is under `app/src/main/cpp/`.

## {{ h_links }}

- [AutoJs6]({{ autojs6_docs_url }})
- [libimagequant 2.17.0]({{ libimagequant_source_url }})
- [libpng 1.6.49]({{ libpng_source_url }})
