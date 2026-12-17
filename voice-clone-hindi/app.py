import os
import tempfile
from pathlib import Path

import gradio as gr
import numpy as np
import soundfile as sf
from transformers import AutoModel

MODEL_ID = "ai4bharat/IndicF5"
SUPPORTED_LANGUAGES = [
    "Hindi", "Bengali", "Tamil", "Telugu", "Marathi", "Gujarati",
    "Kannada", "Malayalam", "Punjabi", "Odia", "Assamese"
]

_model = None


def load_model():
    global _model
    if _model is None:
        token = os.getenv("HF_TOKEN")
        _model = AutoModel.from_pretrained(
            MODEL_ID,
            trust_remote_code=True,
            token=token if token else None,
        )
    return _model


def synthesize(text, reference_audio, reference_transcript, language, permission_confirmed):
    if not permission_confirmed:
        raise gr.Error("Please confirm that you own this voice or have the speaker's explicit permission.")
    if not text or not text.strip():
        raise gr.Error("Enter the text you want the cloned voice to speak.")
    if not reference_audio:
        raise gr.Error("Upload a clear reference voice recording.")
    if not reference_transcript or not reference_transcript.strip():
        raise gr.Error("Enter the exact words spoken in the reference recording.")
    if len(text) > 1800:
        raise gr.Error("Please keep each generation under 1,800 characters.")

    model = load_model()
    audio = model(
        text.strip(),
        ref_audio_path=str(reference_audio),
        ref_text=reference_transcript.strip(),
    )

    audio = np.asarray(audio)
    if audio.dtype == np.int16:
        audio = audio.astype(np.float32) / 32768.0
    else:
        audio = audio.astype(np.float32)
    audio = np.nan_to_num(audio)
    peak = float(np.max(np.abs(audio))) if audio.size else 0.0
    if peak > 1.0:
        audio = audio / peak

    output_path = tempfile.NamedTemporaryFile(suffix=".wav", delete=False).name
    sf.write(output_path, audio, 24000)
    return output_path


with gr.Blocks(title="Voice Clone Hindi", theme=gr.themes.Soft()) as demo:
    gr.Markdown(
        """
        # 🎙️ Voice Clone Studio
        **अपनी आवाज़ के नमूने से टेक्स्ट को उसी आवाज़ में बोलें।**

        Hindi सहित 11 भारतीय भाषाएँ। यह ऐप AI4Bharat IndicF5 मॉडल पर आधारित है।
        """
    )
    with gr.Row():
        with gr.Column():
            target_text = gr.Textbox(
                label="बुलवाने वाला टेक्स्ट",
                placeholder="यहाँ हिंदी में अपना टेक्स्ट लिखें…",
                lines=5,
                max_lines=10,
            )
            language = gr.Dropdown(
                choices=SUPPORTED_LANGUAGES,
                value="Hindi",
                label="भाषा",
            )
            reference_audio = gr.Audio(
                sources=["upload", "microphone"],
                type="filepath",
                label="आवाज़ का नमूना (साफ़ रिकॉर्डिंग)",
            )
            reference_transcript = gr.Textbox(
                label="नमूने में बोले गए शब्द (जैसे के तैसे)",
                placeholder="रिकॉर्डिंग में जो बोला गया है, वही यहाँ लिखें…",
                lines=3,
            )
            permission = gr.Checkbox(
                label="मैं इस आवाज़ का मालिक हूँ या मुझे आवाज़ के मालिक की स्पष्ट अनुमति मिली है।",
                value=False,
            )
            generate = gr.Button("आवाज़ बनाओ", variant="primary")
        with gr.Column():
            output = gr.Audio(label="तैयार आवाज़", type="filepath")
            gr.Markdown(
                """
                **बेहतर परिणाम के लिए**
                - 10–15 सेकंड की साफ़, बिना संगीत वाली रिकॉर्डिंग दें।
                - रिकॉर्डिंग में बोले गए शब्दों का सही transcript लिखें।
                - शांत जगह में रिकॉर्ड करें; दूसरे लोगों की आवाज़ न हो।
                """
            )
    generate.click(
        fn=synthesize,
        inputs=[target_text, reference_audio, reference_transcript, language, permission],
        outputs=output,
    )
    gr.Markdown(
        """
        ---
        **गोपनीयता:** आपकी रिकॉर्डिंग को GitHub पर अपलोड नहीं किया जाता। इसे केवल अपनी आवाज़ या स्पष्ट अनुमति वाली आवाज़ के लिए इस्तेमाल करें।
        """
    )

if __name__ == "__main__":
    demo.queue().launch(server_name="0.0.0.0", server_port=int(os.getenv("PORT", "7860")))
