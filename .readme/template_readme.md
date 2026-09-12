<!--suppress HtmlDeprecatedAttribute, HttpUrlsUsage -->

<div align="center">
  <p>
    <picture>
      <img src="{{ repo_url }}/blob/master/app/src/main/res/mipmap/ic_launcher.png?raw=true" alt="autojs6-plugin-image-quantization-ic-launcher" border="0" width="128" />
    </picture>
  </p>

  <h1>AutoJs6 Image Quantization</h1>

  <p>{{ text_plugin_synopsis }}</p>

  <p>
    <a href="{{ repo_url }}/releases"><img alt="GitHub release (latest by date)" src="https://img.shields.io/github/v/release/{{ repo_slug }}?label=Release"/></a>
    <a href="{{ repo_url }}/issues"><img alt="GitHub closed issues" src="https://img.shields.io/github/issues/{{ repo_slug }}?color=A24232&label=Issues"/></a>
    <a href="{{ repo_url }}/commit/{{ created_commit }}"><img alt="Created" src="https://img.shields.io/date/{{ created_timestamp }}?color=2e7d32&label=Created"/></a>
    <br>
    <a href="{{ android_studio_url }}"><img alt="Android Studio" src="https://img.shields.io/badge/Android%20Studio-{{ minimum_ide_version }}+-B64FC8"/></a>
    <a href="{{ intellij_idea_url }}"><img alt="IntelliJ IDEA" src="https://img.shields.io/badge/IntelliJ%20IDEA-{{ minimum_ide_version }}+-EE4677"/></a>
    <a href="{{ license_url }}"><img alt="GitHub License" src="https://img.shields.io/github/license/{{ repo_slug }}?color=534BAE&label=License"/></a>
  </p>
</div>

### {{ h3_languages_with_ascii }}

{{ p_languages_all_supported_for_readme }}:

{{ placeholder_ul_languages_all_supported }}

### {{ h3_introduction }}

{{ p_introduction }}

### {{ h3_script_guide }}

{{ p_script_guide }}

- [{{ text_runnable_example }}]({{ repo_url }}/blob/master/examples/png-quantization.js)
- [{{ text_full_guide }}]({{ repo_url }}/blob/master/{{ guide_path }})

### {{ h3_effect_comparison }}

{{ p_effect_intro }}

| {{ text_original_png }} | {{ text_quantized_png }} |
| --- | --- |
| <img src="{{ repo_url }}/blob/master/docs/assets/market-source.png?raw=true" alt="{{ text_original_png }}" width="480" /> | <img src="{{ repo_url }}/blob/master/docs/assets/market-quantized.png?raw=true" alt="{{ text_quantized_png }}" width="480" /> |
| {{ text_original_caption }} | {{ text_quantized_caption }} |

{{ p_effect_metrics }}

{{ p_effect_visual }}

### {{ h3_highlights }}

{{ placeholder_highlights }}

### {{ h3_how_it_works }}

{{ p_how_it_works }}

### {{ h3_usage }}

{{ placeholder_usage_steps }}

### {{ h3_faq }}

{{ placeholder_faq }}

### {{ h3_technical }}

{{ p_technical_intro }}

```text
applicationId={{ plugin_application_id }}
pluginId={{ plugin_id }}
engine={{ plugin_engine }}
variant={{ plugin_variant }}
contractVersion={{ plugin_contract_version }}
optionsApiVersion={{ options_api_version }}
requiredHostVersionCode={{ required_host_version_code }}
nativeLibrary=lib{{ native_library_name }}.so
androidNdk={{ native_ndk_version }}
stl={{ native_stl }}
runtimeProbe={{ runtime_probe }}
discovery=org.autojs.plugin.INFO|org.autojs.plugin.IMAGE_QUANT
category=imagequant-runtime
```

{{ p_contract }}

**{{ h4_abis }}**

```text
{{ supported_abis }}
```

{{ p_abis }}

**{{ h4_runtime }}**

{{ p_runtime }}

### {{ h3_build }}

{{ p_build }}:

```powershell
.\gradlew.bat :app:testDebugUnitTest :app:verifyImageQuantApks
```

{{ p_publishable_release_verification }}:

```powershell
.\gradlew.bat :app:verifyImageQuantPublishableApks
```

### {{ h3_roadmap }}

{{ p_roadmap }}

- [ROADMAP.md]({{ repo_url }}/blob/master/ROADMAP.md)

### {{ h3_release_history }}

{{ placeholder_latest_release_history }}

##### {{ h5_for_more_release_history }}

* {{ placeholder_read_more_in_changelog_md }}

### {{ h3_license }}

{{ p_license }}

{{ p_license_assets }}

### {{ h3_resource_layout }}

```text
.readme/lang_*.json
.changelog/lang_*.json
.python/generate_markdown.py
app/src/main/res/values-*/strings.xml
app/src/main/res/raw-*/plugin_instruction.md
app/src/main/assets/doc/CHANGELOG-*.md
```

{{ p_resource_layout }}.

### {{ h3_links }}

- [AutoJs6]({{ autojs6_docs_url }})
- [libimagequant 2.17.0]({{ libimagequant_source_url }})
- [libpng 1.6.49]({{ libpng_source_url }})


[16 KB page alignment and build verification](https://github.com/SuperMonster003/AutoJs6-Plugin-Image-Quantization/blob/master/docs/16kb.md)
