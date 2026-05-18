import React, { useState, useRef } from "react";
import { motion, AnimatePresence } from "framer-motion";
import { Mic, Square, Loader2, Waves } from "lucide-react";
import axios from "axios";
import { apiUrl } from "../api";

const VoraInterface = ({ userId, onTaskCapture }) => {
    const [isRecording, setIsRecording] = useState(false);
    const [isProcessing, setIsProcessing] = useState(false);
    const mediaRecorderRef = useRef(null);
    const audioChunksRef = useRef([]);

    const startRecording = async () => {
        try {
            const stream = await navigator.mediaDevices.getUserMedia({ audio: true });
            const mediaRecorder = new MediaRecorder(stream, { mimeType: "audio/webm" });
            mediaRecorderRef.current = mediaRecorder;
            audioChunksRef.current = [];

            mediaRecorder.ondataavailable = (event) => {
                if (event.data.size > 0) {
                    audioChunksRef.current.push(event.data);
                }
            };

            mediaRecorder.onstop = async () => {
                const audioBlob = new Blob(audioChunksRef.current, { type: "audio/webm" });
                if (audioBlob.size === 0) {
                    alert("I did not catch any audio. Please try recording again for a little longer.");
                    setIsProcessing(false);
                    return;
                }
                await sendAudioToBackend(audioBlob);
            };

            mediaRecorder.start(1000);
            setIsRecording(true);
        } catch {
            alert("Microphone access is required to use Vora.");
        }
    };

    const stopRecording = () => {
        if (mediaRecorderRef.current && isRecording) {
            if (mediaRecorderRef.current.state === "recording") {
                mediaRecorderRef.current.requestData();
            }
            mediaRecorderRef.current.stop();
            mediaRecorderRef.current.stream.getTracks().forEach(track => track.stop());
            setIsRecording(false);
        }
    };

    const sendAudioToBackend = async (audioBlob) => {
        setIsProcessing(true);
        const formData = new FormData();
        formData.append("audio", new File([audioBlob], "capture.webm", { type: "audio/webm" }));

        try {
            await axios.post(apiUrl(`/api/v1/capture/voice?userId=${userId}`), formData, {
                headers: { "Content-Type": "multipart/form-data", "Accept-Language": "ar" }
            });
            onTaskCapture();
        } catch {
            alert("I could not save that recording. Please check that the backend is running and try again.");
        } finally {
            setIsProcessing(false);
        }
    };

    return (
        <div className="relative flex h-[190px] w-full flex-col items-center justify-center overflow-hidden rounded-[32px] border border-white/10 bg-white/[0.035] shadow-[0_-30px_120px_rgba(79,70,229,0.16),0_24px_80px_rgba(0,0,0,0.55)] backdrop-blur-2xl group">
            <AnimatePresence>
                {isRecording && (
                    <motion.div
                        initial={{ opacity: 0 }}
                        animate={{ opacity: 1 }}
                        exit={{ opacity: 0 }}
                        className="absolute inset-0 bg-gradient-to-t from-indigo-900/30 to-transparent pointer-events-none"
                    />
                )}
            </AnimatePresence>

            <div className="relative flex h-[122px] w-[122px] items-center justify-center">
                {isRecording && (
                    <>
                        <motion.div
                            className="absolute inset-0 rounded-full border border-indigo-500/30"
                            animate={{ scale: [1, 2], opacity: [0.8, 0] }}
                            transition={{ duration: 1.5, repeat: Infinity, ease: "easeOut" }}
                        />
                        <motion.div
                            className="absolute inset-0 rounded-full border border-purple-500/20"
                            animate={{ scale: [1, 2.5], opacity: [0.6, 0] }}
                            transition={{ duration: 2, repeat: Infinity, ease: "easeOut", delay: 0.4 }}
                        />
                    </>
                )}

                <motion.button
                    onClick={isRecording ? stopRecording : startRecording}
                    disabled={isProcessing}
                    whileHover={{ scale: 1.05, boxShadow: "0 0 30px rgba(79,70,229,0.3)" }}
                    whileTap={{ scale: 0.95 }}
                    className={`relative z-10 w-28 h-28 rounded-full flex items-center justify-center transition-all duration-500 ${
                        isProcessing ? "bg-gray-900 shadow-[0_0_20px_rgba(255,255,255,0.05)] border border-gray-800"
                        : isRecording ? "bg-gradient-to-br from-red-600 to-rose-700 shadow-[0_0_40px_rgba(225,29,72,0.6)] border border-red-400"
                        : "bg-black/60 hover:bg-[#101024] border border-indigo-300/25 shadow-[0_0_40px_rgba(79,70,229,0.18)]"
                    }`}
                >
                    {isProcessing ? (
                        <Loader2 className="w-10 h-10 text-indigo-400 animate-spin" />
                    ) : isRecording ? (
                        <Square className="w-10 h-10 text-white" fill="currentColor" />
                    ) : (
                        <Mic className="w-10 h-10 text-indigo-400" />
                    )}
                </motion.button>
            </div>

            <div className="mt-1 flex flex-col items-center z-10">
                <p className="text-sm font-mono tracking-widest uppercase transition-colors duration-300 mb-2">
                    {isProcessing ? (
                        <span className="text-indigo-400 animate-pulse glow-text text-center" dir="auto">Processing Intelligence... (استخراج البيانات)</span>
                    ) : isRecording ? (
                        <span className="text-red-400 font-bold tracking-widest flex items-center gap-2">
                            <Waves className="w-4 h-4 animate-pulse" /> Recording... (تحدث الآن)
                        </span>
                    ) : (
                        <span className="text-gray-500 group-hover:text-gray-300 transition-colors">Tap to Capture</span>
                    )}
                </p>
                <p className="text-[10px] text-gray-600 font-mono text-center" dir="auto">Supports English & Arabic (يدعم العربية)</p>
            </div>
        </div>
    );
};

export default VoraInterface;
