# Sagittarius Sentinel

[Tagged release: v0.1-router-preview](https://github.com/anchit77702/sagittarius-sentinel/releases/tag/v0.1-router-preview) — Download the standalone Java router source preview, not a full Android or Windows agent.

A local-first, voice-oriented personal assistant prototype for Android and Windows, built around resource-efficient specialist selection.

> **Public code preview:** this repository contains the actual Android project's deterministic routing component and a standalone Java demonstration. It is not the full mobile app, Windows client or a public installer. The private preview currently requires a notification tap to continue after a background wake.

## Architecture

```mermaid
flowchart TD
  A[Typed or voice input] --> B[Command router]
  B --> C[Local text or code specialist]
  B --> D[Selected-media specialist]
  B --> E[Workflow planner]
  B --> F[Paired laptop for heavier tasks]
  B --> G[Clarification or no action]
  C --> H[Response]
  D --> H
  E --> I[Reviewable preview]
  F --> H
```

Design priorities: lightweight idle wake detection, at most one active expert model at a time, bounded local processing, selected-file-only media access, explicit review for external actions, and no automatic message sending.

## Run the public Java demo

Requires JDK 17 or newer. No AI weights, Android SDK, network connection or permissions are needed for this routing-only demonstration.

```bash
javac -d out src/com/sagittarius/sentinel/preview/ExpertRouter.java src/com/sagittarius/sentinel/preview/RouterDemo.java
java -cp out com.sagittarius.sentinel.preview.RouterDemo
java -cp out com.sagittarius.sentinel.preview.RouterDemo "Read the selected photo"
```

The demo returns a specialist category and an explanation. It does not read real files, record audio, execute code, send messages or perform device actions. The included tests exercise ten synthetic requests and distinguish commands from examples and negations.

## Current prototype milestones

- Android preview: automatic expert selection, local selected-photo OCR, selected-audio transcription, short text and workflow previews, opt-in background wake keyword.
- Windows preview: automatic specialist selection, offline media processing, optional paired-device handoff and background wake prototype.
- Release limitations: no general photo-library search, no guaranteed always-on wake after force stop, and no verified background no-tap command flow. Real-device paired media routing and full release certification remain in progress.

This public preview omits device pairing keys, voice recordings, personal test data, private configurations, model weights, compiled APKs and logs.
