import React, { useState, useRef } from 'react';
import { motion } from 'framer-motion';
import { Mic, Square, Loader2 } from 'lucide-react';
import axios from 'axios';

const AuraInterface = ({ userId, onTaskCapture }) => {
    const [isRecording, setIsRecording] = useState(false);
    const [isProcessing, setIsProcessing] = useState(false);
    const mediaRecorderRef = useRef(null);
    const audioChunksRef = useRef([]);

    const startRecording = async () => {
        try {
            const stream = await navigator.mediaDevices.getUserMedia({ audio: true });
            const mediaRecorder = new MediaRecorder(stream, { mimeType: 'audio/webm' });
            mediaRecorderRef.current = mediaRecorder;
            audioChunksRef.current = [];

            mediaRecorder.ondataavailable = (event) => {
                if (event.data.size > 0) {
                    audioChunksRef.current.push(event.data);
                }
            };

            mediaRecorder.onstop = async () => {
                const audioBlob = new Blob(audioChunksRef.current, { type: 'audio/webm' });
                await sendAudioToBackend(audioBlob);
            };

            mediaRecorder.start();
            setIsRecording(true);
        } catch (error) {
            console.error("Error accessing microphone:", error);
            alert("Microphone access is required to use Vora.");
        }
    };

    const stopRecording = () => {
        if (mediaRecorderRef.current && isRecording) {
            mediaRecorderRef.current.stop();
            mediaRecorderRef.current.stream.getTracks().forEach(track => track.stop());
            setIsRecording(false);
        }
    };

    const sendAudioToBackend = async (audioBlob) => {
        setIsProcessing(true);
        const formData = new FormData();
        formData.append('audio', new File([audioBlob], 'capture.webm', { type: 'audio/webm' }));

        const API_URL = import.meta.env.VITE_API_URL || 'http://localhost:8080';

        try {
            const response = await axios.post(`${API_URL}/api/v1/capture/voice?userId=${userId}`, formData, {
                headers: { 'Content-Type': 'multipart/form-data' }
            });
            console.log('Capture processed:', response.data);
            onTaskCapture(); // Trigger a refresh of the Task Hub
        } catch (error) {
            console.error("Error sending capture to server:", error);
        } finally {
            setIsProcessing(false);
        }
    };

    return (
        <div className="flex flex-col items-center justify-center p-8 bg-dark h-full w-full rounded-2xl shadow-[0_0_40px_rgba(0,112,243,0.05)] border border-[#1a1a1a]">
            <h2 className="text-3xl font-light tracking-widest text-[#F5F5F5] mb-12">
                A U R A
            </h2>

            <div className="relative flex items-center justify-center w-64 h-64">
                {/* Aura Pulsing Glow (Active when recording) */}
                {isRecording && (
                    <motion.div
                        className="absolute inset-0 rounded-full bg-aura/20 blur-xl"
                        animate={{ scale: [1, 1.5, 1], opacity: [0.3, 0.7, 0.3] }}
                        transition={{ duration: 2, repeat: Infinity, ease: "easeInOut" }}
                    />
                )}

                {/* Main Capture Button */}
                <motion.button
                    onClick={isRecording ? stopRecording : startRecording}
                    disabled={isProcessing}
                    whileHover={{ scale: 1.05 }}
                    whileTap={{ scale: 0.95 }}
                    className={`relative z-10 w-32 h-32 rounded-full flex items-center justify-center shadow-lg transition-colors border ${
                        isProcessing ? "bg-gray-800 border-gray-600" 
                        : isRecording ? "bg-red-500/10 border-red-500/50" 
                        : "bg-[#0A0A0A] border-[#1f1f1f] hover:border-aura/50"
                    }`}
                >
                    {isProcessing ? (
                        <Loader2 className="w-10 h-10 text-aura animate-spin" />
                    ) : isRecording ? (
                        <Square className="w-10 h-10 text-red-500" fill="currentColor" />
                    ) : (
                        <Mic className="w-10 h-10 text-[#F5F5F5]" />
                    )}
                </motion.button>
            </div>
            
            <p className="mt-8 text-sm text-gray-500 font-mono uppercase tracking-wider">
                {isProcessing ? "Extracting intelligence..." : isRecording ? "Listening to your thoughts..." : "Tap to capture"}
            </p>
        </div>
    );
};

export default AuraInterface;