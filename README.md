# kmpy-python-dotenv

Kotlin Multiplatform transliteration of [theskumar/python-dotenv `v1.2.4`][upstream]. The unmodified Python sources and license are pinned under `tmp/python-dotenv-1.2.4/`.

## Translated modules

Batch-generated via [scripts/regenerate-python.sh](scripts/regenerate-python.sh) using `python-kotlin-antlr translate-batch` (`io.github.kotlinmania.pythonantlr`):

- `src/dotenv/version.py` -> `io.github.kotlinmania.dotenv` ([Version.kt](src/common/commonMain/kotlin/io/github/kotlinmania/dotenv/Version.kt))
- `src/dotenv/variables.py` -> `io.github.kotlinmania.dotenv` ([Variables.kt](src/common/commonMain/kotlin/io/github/kotlinmania/dotenv/Variables.kt))
- `src/dotenv/parser.py` -> `io.github.kotlinmania.dotenv` ([Parser.kt](src/common/commonMain/kotlin/io/github/kotlinmania/dotenv/Parser.kt))

Deferred upstream modules outside this library scope:
- `src/dotenv/cli.py`: CLI wrapper depending on `click` (deferred until `kmpy-click` is transliterated).
- `src/dotenv/ipython.py`: IPython notebook `%dotenv` magic extension (CPython interactive shell specific).
- `src/dotenv/__main__.py`: CLI entrypoint delegating to `cli.py`.

## Verification

```sh
./scripts/regenerate-python.sh --check
./gradlew test
./gradlew build
```

[upstream]: https://github.com/theskumar/python-dotenv/tree/v1.2.4
