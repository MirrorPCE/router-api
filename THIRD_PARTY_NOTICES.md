# Third-Party Notices (Mirror-Router & Mirror-Stepper Proprietary SDK)

This SDK integrates and distributes software components and open-weight model architectures from the following upstream projects. All required upstream copyright notices, license texts, and modification disclosures are preserved in full under [`licenses/`](./licenses/).

## 1. Upstream Models & Engines

| Component | Upstream Source / Locked Revision | License | Location of Full License Text |
| :--- | :--- | :--- | :--- |
| **0.8B Decision Model** | [`internlm/Intern-Decision-0.8B`](https://huggingface.co/internlm/Intern-Decision-0.8B), derived from [`Qwen/Qwen3.5-0.8B`](https://huggingface.co/Qwen/Qwen3.5-0.8B); further fine-tuned and quantized by JadeAurum (MirrorPCE) (weight snapshot digest locked per commercial release SBOM) | **Apache License 2.0** | [LICENSE-APACHE-2.0.txt](./licenses/LICENSE-APACHE-2.0.txt), [LICENSE-QWEN.txt](./licenses/LICENSE-QWEN.txt) |
| **Embedding Screener Model** | [`google/embeddinggemma-2`](https://huggingface.co/google/embeddinggemma-2) (`EmbeddingGemma2Model`, verified `license: apache-2.0` in upstream model card, revision `914f7f89142e33e77833254d9c9b90c3cef7303b`); further fine-tuned and quantized by JadeAurum (MirrorPCE) | **Apache License 2.0** | [LICENSE-APACHE-2.0.txt](./licenses/LICENSE-APACHE-2.0.txt) |
| **MNN Inference Engine** | [`alibaba/MNN`](https://github.com/alibaba/MNN), commit `85c9ba38cbf48ec9969a93a1375e20b353e4df90` (`libMNN.so`, `libMNN_Express.so`, `libllm.so`) | **Apache License 2.0** | [LICENSE-MNN.txt](./licenses/LICENSE-MNN.txt) |
| **llama.cpp / GGML** | [`ggml-org/llama.cpp`](https://github.com/ggml-org/llama.cpp), commit `cd959bae99ff4bed22bef2604f45241c09bbb8c8` (`libllama.a`, `libggml*.a`, statically linked) | **MIT License** | [LICENSE-LLAMA-MIT.txt](./licenses/LICENSE-LLAMA-MIT.txt) |
| **Android NDK C++ Runtime** | Android NDK LLVM `libc++_shared.so` (r27c) | **Apache License 2.0 with LLVM Exception** | [LICENSE-NDK-LLVM.txt](./licenses/LICENSE-NDK-LLVM.txt) |
| **Cryptography & Pack Container** | JadeAurum first-party C++17 implementation (SHA-256, SHA-512, RFC 8032 Ed25519 verify, AES-256-GCM w/ ARMv8 AES+PMULL) | Proprietary (JadeAurum) | — |

## 2. Notice of Modifications & Proprietary IP Boundary

- Per **Apache License 2.0 §4(b)–(d)** and **MIT License**:
  1. Upstream model architectures and original base weights remain licensed under **Apache License 2.0**.
  2. Proprietary routing assets, model adaptation deltas (`Mirror-Router` and `Mirror-Stepper` closed-source increments sharing the base runtime), native orchestration engine (`libmirror_router.so`), and `.mrpack` container remain permanently closed-source and proprietary to **JadeAurum (玉可金)**; they are authorized for bundled distribution with the official **Mirror Origin** (`MirrorPCE`) release only and are not distributed as a standalone free binary SDK to external developers (enterprise/OEM inquiries: `contact@mirrorpce.com`). The narrow interface contract (`router-api`) is separately licensed under **Apache License 2.0**.
  3. All required upstream license texts and direct dependency notices are bundled under `licenses/` (and `META-INF/licenses/` inside the `.aar` archive) and verified by automated release CI gates; full transitive binary SBOM verification and independent legal sign-off remain tracked commercial GA prerequisites.
  4. Direct dynamic dependencies (`NEEDED`) verified on `libmirror_router.so` (`arm64-v8a`) consist of:
     - Bundled inference libraries: `libMNN.so`, `libMNN_Express.so`, `libllm.so` (Apache License 2.0);
     - Statically linked inference engine: `llama.cpp` / GGML (MIT License);
     - Android NDK runtime & system libraries: `libc++_shared.so` (Android NDK LLVM libc++, Apache 2.0 with LLVM Exception), `libdl`, `libm`, `liblog`, `libandroid`, and `libc`.
     `libmirror_router.so` contains no undefined network socket imports and links no GPL/LGPL libraries; full transitive verification across all bundled `.so` binaries and final legal/SBOM review remain tracked commercial GA prerequisites.
