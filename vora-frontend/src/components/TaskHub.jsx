import React, { useEffect, useState } from 'react';
import axios from 'axios';
import { motion } from 'framer-motion';
import { CheckCircle2, Circle } from 'lucide-react';

const TaskHub = ({ refreshKey }) => {
    const [tasks, setTasks] = useState([]);
    const [loading, setLoading] = useState(true);

    useEffect(() => {
        fetchTasks();
    }, [refreshKey]);

    const fetchTasks = async () => {
        setLoading(true);
        const API_URL = import.meta.env.VITE_API_URL || 'http://localhost:8080';
        try {
            const response = await axios.get(`${API_URL}/api/v1/tasks/today`);
            setTasks(response.data);
        } catch (error) {
            console.error("Error fetching tasks:", error);
        } finally {
            setLoading(false);
        }
    };

    return (
        <div className="w-80 h-full bg-[#080808] border-l border-[#1a1a1a] p-6 overflow-y-auto">
            <h3 className="text-xl font-semibold mb-6 flex items-center gap-2 text-[#F5F5F5]">
                <span className="w-2 h-2 rounded-full bg-aura"></span>
                Today's Focus
            </h3>

            {loading ? (
                <div className="text-gray-500 text-sm animate-pulse">Loading actions...</div>
            ) : tasks.length === 0 ? (
                <div className="text-gray-600 text-sm">No pending tasks for today.</div>
            ) : (
                <div className="space-y-4">
                    {tasks.map((task, index) => (
                        <motion.div 
                            key={task.id}
                            initial={{ opacity: 0, x: 20 }}
                            animate={{ opacity: 1, x: 0 }}
                            transition={{ delay: index * 0.1 }}
                            className="p-4 rounded-xl bg-[#111] border border-[#1a1a1a] hover:border-[#333] transition-colors cursor-pointer group"
                        >
                            <div className="flex items-start gap-3">
                                <button className="mt-1 flex-shrink-0 text-gray-500 group-hover:text-aura transition-colors">
                                    <Circle size={18} />
                                </button>
                                <div>
                                    <p className="text-sm text-gray-300 leading-relaxed font-medium">
                                        {task.taskDescription}
                                    </p>
                                    <span className="text-[10px] uppercase tracking-wider text-gray-600 mt-2 block font-mono">
                                        Extracted Action
                                    </span>
                                </div>
                            </div>
                        </motion.div>
                    ))}
                </div>
            )}
        </div>
    );
};

export default TaskHub;