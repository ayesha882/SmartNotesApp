# 🧠 SmartNotes – Offline AI Text Summarizer

[![Android](https://img.shields.io/badge/Platform-Android-green?logo=android)](https://developer.android.com/)
[![Kotlin](https://img.shields.io/badge/Language-Kotlin-blue?logo=kotlin)](https://kotlinlang.org/)
[![Jetpack Compose](https://img.shields.io/badge/UI-Jetpack%20Compose-purple?logo=jetpackcompose)](https://developer.android.com/jetpack/compose)
[![TensorFlow Lite](https://img.shields.io/badge/AI-TensorFlow%20Lite-orange?logo=tensorflow)](https://www.tensorflow.org/lite)

### 🚀 Overview
**SmartNotes** is an Android app built with **Jetpack Compose** and **Kotlin** that performs **offline text summarization** using **TensorFlow Lite**.  
It demonstrates how AI models can run locally on mobile devices—ensuring **speed**, **privacy**, and **no dependency on network connectivity**.

---

### 🧩 Features
- ✂️ **Offline AI Summarization** — summarizes long text using a TensorFlow Lite model (DistilBERT).  
- 🧠 **Fallback Extractive Engine** — works even without downloading a large `.tflite` file.  
- 💾 **Local Only** — no API calls or external dependencies.  
- ⚡ **Jetpack Compose UI** — clean and modern interface.  
- 🔐 **Privacy-Focused** — all processing happens on-device.

---

### 🧠 AI Integration
| Component | Description |
|------------|--------------|
| **Model** | DistilBERT (fine-tuned for text summarization, converted to `.tflite`) |
| **Framework** | TensorFlow Lite |
| **Implementation** | Kotlin `Interpreter` API |
| **Fallback** | Lightweight extractive summarizer |
| **Offline** | 100% local – no internet required |

**Model Input:** Raw text  
**Model Output:** Summarized text (shortened paragraph)

---

### 🧱 Tech Stack
| Layer | Technology |
|-------|-------------|
| **Language** | Kotlin |
| **UI** | Jetpack Compose |
| **AI Framework** | TensorFlow Lite |
| **Architecture** | MVVM (simplified) |
| **Local Storage** | In-memory |
| **Devices Tested** | Vivo v25e (Android 14)

---
