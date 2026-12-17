---
title: Voice Clone Studio Hindi
emoji: 🎙️
colorFrom: blue
colorTo: purple
sdk: gradio
sdk_version: 5.20.0
app_file: app.py
pinned: false
---

# Voice Clone Studio Hindi

A Gradio app for zero-shot voice-cloning TTS in 11 Indian languages using [AI4Bharat/IndicF5](https://huggingface.co/ai4bharat/IndicF5).

## Deploy on Hugging Face Spaces (free CPU tier can be slow)

1. Create a new **Gradio Space** at https://huggingface.co/new-space.
2. Open the model page https://huggingface.co/ai4bharat/IndicF5 and sign in. Accept the model access conditions.
3. In your Space, open **Settings → Variables and secrets** and add a secret named `HF_TOKEN` containing your Hugging Face access token.
4. Upload the contents of this folder (`app.py`, `requirements.txt`, and this `README.md`) to the Space.
5. Wait for the Space to build. The first model load can take several minutes.

## Run locally

Use Python 3.10 or newer. Install the dependencies in `requirements.txt`, accept the model conditions on Hugging Face, and set `HF_TOKEN` in your environment if required.

```bash
pip install -r requirements.txt
python app.py
```

## Inputs

- Target text to speak.
- A clean reference voice recording.
- The exact transcript spoken in that recording.
- Confirmation that you own the voice or have explicit permission to clone it.

The model supports Assamese, Bengali, Gujarati, Hindi, Kannada, Malayalam, Marathi, Odia, Punjabi, Tamil and Telugu. Select the intended language in the interface; the current IndicF5 inference call uses the text script and reference audio as its conditioning inputs.

## Important

- The model repository is gated: users must accept its access conditions before downloading the weights.
- A free CPU Space may be slow or may run out of memory. A GPU Space may cost money.
- The app does not train or permanently save a separate voice model. It uses the reference clip for each generation.
- Clone only your own voice or a voice for which you have explicit permission. See the model's terms on its Hugging Face page.
