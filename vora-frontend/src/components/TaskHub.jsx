import React, { useEffect, useState } from "react";
import axios from "axios";
import { motion, AnimatePresence } from "framer-motion";
import { Circle, Sparkles, CheckCircle2, Trash2, X } from "lucide-react";
import { apiUrl } from "../api";

const TaskHub = ({ refreshKey, onTaskUpdate, isOpen = true, onClose }) => {
    const [tasks, setTasks] = useState([]);
    const [selectedTaskId, setSelectedTaskId] = useState(null);
    const [loading, setLoading] = useState(true);

    useEffect(() => {
        fetchTasks();
    }, [refreshKey]);

    const fetchTasks = async () => {
        setLoading(true);
        try {
            const response = await axios.get(apiUrl("/api/v1/tasks/today"));
            const activeTasks = response.data.filter(t => !t.completed);
            setTasks(activeTasks);
            setSelectedTaskId(current => activeTasks.some(task => task.id === current) ? current : null);
        } catch {
            setTasks([]);
        } finally {
            setLoading(false);
        }
    };

    const completeTask = async (id) => {
        try {
            await axios.put(apiUrl(`/api/v1/tasks/${id}/complete`));
            setTasks(tasks.filter(t => t.id !== id));
            if (selectedTaskId === id) setSelectedTaskId(null);
            if(onTaskUpdate) onTaskUpdate();
        } catch {
            alert("I could not mark that task as done. Please try again.");
        }
    }

    const deleteTask = async (id) => {
        try {
            await axios.delete(apiUrl(`/api/v1/tasks/${id}`));
            setTasks(tasks.filter(t => t.id !== id));
            if (selectedTaskId === id) setSelectedTaskId(null);
            if(onTaskUpdate) onTaskUpdate();
        } catch {
            alert("I could not delete that task. Please try again.");
        }
    }

    const selectedTask = tasks.find(task => task.id === selectedTaskId);

    return (
        <AnimatePresence>
        {isOpen && (
        <>
        <motion.button
            type="button"
            initial={{ opacity: 0 }}
            animate={{ opacity: 1 }}
            exit={{ opacity: 0 }}
            onClick={onClose}
            className="fixed inset-0 z-30 bg-black/35 backdrop-blur-[2px]"
            aria-label="Close tasks overlay"
        />
        <motion.aside
            initial={{ x: 420, opacity: 0.35 }}
            animate={{ x: 0, opacity: 1 }}
            exit={{ x: 420, opacity: 0 }}
            transition={{ type: "spring", stiffness: 260, damping: 28 }}
            className="fixed right-0 top-0 z-40 h-screen w-[min(420px,calc(100vw-24px))] overflow-y-auto border-l border-white/10 bg-black/70 p-6 shadow-[-32px_0_90px_rgba(0,0,0,0.65)] backdrop-blur-2xl"
        >
            <div className="flex items-center justify-between mb-8">
                <h3 className="text-lg font-bold tracking-wider flex items-center gap-3 text-white">
                    <Sparkles className="w-5 h-5 text-indigo-400" />
                    ACTION HUB
                </h3>
                <div className="flex items-center gap-3">
                    <span className="text-xs font-mono bg-indigo-500/10 text-indigo-400 px-2 py-1 rounded-md border border-indigo-500/20">
                        {tasks.length} {tasks.length === 1 ? "Task" : "Tasks"}
                    </span>
                    <button
                        type="button"
                        onClick={onClose}
                        className="flex h-9 w-9 items-center justify-center rounded-full border border-white/10 bg-white/5 text-white/60 transition-colors hover:border-red-300/30 hover:bg-red-400/10 hover:text-red-100"
                        aria-label="Close tasks"
                    >
                        <X size={17} />
                    </button>
                </div>
            </div>

            {loading ? (
                <div className="flex flex-col gap-4">
                    {[1, 2, 3].map(i => (
                        <div key={i} className="h-20 bg-gray-900/50 rounded-2xl animate-pulse border border-white/5"></div>
                    ))}
                </div>
            ) : tasks.length === 0 ? (
                <div className="flex flex-col items-center justify-center h-40 text-center space-y-3">
                    <div className="w-12 h-12 rounded-full glass-panel flex items-center justify-center">
                        <CheckCircle2 className="w-6 h-6 text-gray-600" />
                    </div>
                    <div className="text-gray-500 text-sm font-light">All clear. Speak to add thoughts.</div>
                </div>
            ) : (
                <div className="space-y-4">
                    <AnimatePresence>
                        {tasks.map((task, index) => (
                            <motion.div
                                key={task.id}
                                initial={{ opacity: 0, y: 10, scale: 0.95 }}
                                animate={{ opacity: 1, y: 0, scale: 1 }}
                                exit={{ opacity: 0, scale: 0.9 }}
                                transition={{ delay: index * 0.05, duration: 0.3 }}
                                onClick={() => setSelectedTaskId(task.id)}
                                className={`p-5 rounded-2xl bg-gradient-to-br from-gray-900/80 to-black border transition-all group relative overflow-hidden flex flex-col cursor-pointer ${
                                    selectedTaskId === task.id
                                        ? "border-indigo-400 shadow-[0_0_22px_rgba(79,70,229,0.24)]"
                                        : "border-white/10 hover:border-indigo-500/40 hover:shadow-[0_0_20px_rgba(79,70,229,0.15)]"
                                }`}
                            >
                                <div className="absolute inset-0 bg-gradient-to-r from-indigo-500/0 via-indigo-500/0 to-indigo-500/5 opacity-0 group-hover:opacity-100 transition-opacity"></div>
                                <div className="flex items-start gap-4 relative z-10">
                                    <button
                                        onClick={(event) => {
                                            event.stopPropagation();
                                            setSelectedTaskId(task.id);
                                        }}
                                        className={`mt-1 flex-shrink-0 transition-colors ${selectedTaskId === task.id ? "text-indigo-300" : "text-gray-500 hover:text-indigo-300"}`}
                                        aria-label={`Choose task ${task.description}`}
                                    >
                                        {selectedTaskId === task.id ? <CheckCircle2 size={20} className="stroke-[1.5]" /> : <Circle size={20} className="stroke-[1.5]" />}
                                    </button>
                                    <div className="flex-1">
                                        <p className="text-[15px] text-gray-200 leading-relaxed font-medium" dir="auto">
                                            {task.description}
                                        </p>
                                        <div className="flex justify-between items-center mt-3">
                                            <span className="text-[10px] uppercase tracking-widest text-indigo-400/70 block font-mono bg-indigo-900/20 px-2 py-0.5 rounded border border-indigo-500/20">
                                                Extracted
                                            </span>
                                            <button
                                                onClick={(event) => {
                                                    event.stopPropagation();
                                                    deleteTask(task.id);
                                                }}
                                                className="text-gray-600 hover:text-red-400 opacity-0 group-hover:opacity-100 transition-opacity"
                                                aria-label={`Delete task ${task.description}`}
                                            >
                                                <Trash2 size={16} />
                                            </button>
                                        </div>
                                    </div>
                                </div>
                            </motion.div>
                        ))}
                    </AnimatePresence>
                </div>
            )}

            {selectedTask && (
                <div className="sticky bottom-0 mt-5 rounded-2xl border border-indigo-500/30 bg-black/90 p-4 backdrop-blur-xl shadow-2xl">
                    <div className="mb-3 text-[10px] uppercase tracking-[0.22em] text-indigo-300 font-mono">Selected Task</div>
                    <p className="mb-4 text-sm leading-relaxed text-gray-200" dir="auto">{selectedTask.description}</p>
                    <div className="grid grid-cols-2 gap-3">
                        <button
                            onClick={() => completeTask(selectedTask.id)}
                            className="flex items-center justify-center gap-2 rounded-lg border border-emerald-400/30 bg-emerald-500/10 px-3 py-2 text-sm text-emerald-200 transition-colors hover:bg-emerald-500/20"
                        >
                            <CheckCircle2 size={16} /> Done
                        </button>
                        <button
                            onClick={() => deleteTask(selectedTask.id)}
                            className="flex items-center justify-center gap-2 rounded-lg border border-red-400/30 bg-red-500/10 px-3 py-2 text-sm text-red-200 transition-colors hover:bg-red-500/20"
                        >
                            <Trash2 size={16} /> Delete
                        </button>
                    </div>
                </div>
            )}
        </motion.aside>
        </>
        )}
        </AnimatePresence>
    );
};

export default TaskHub;
