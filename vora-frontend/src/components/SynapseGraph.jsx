import React, { useState, useEffect, useCallback } from 'react';
import ReactFlow, {
  Background,
  Controls,
  applyNodeChanges,
  applyEdgeChanges,
  Handle,
  Position
} from 'reactflow';
import 'reactflow/dist/style.css';
import axios from 'axios';

// Custom Node to match the Dark Luxury Vibe (Glassmorphism)
const CustomNode = ({ data }) => {
  const getCategoryColor = (category) => {
    switch (category?.toLowerCase()) {
      case 'work': return 'border-blue-500/50 text-blue-400';
      case 'insight': return 'border-purple-500/50 text-purple-400';
      case 'urgent': return 'border-red-500/50 text-red-400';
      case 'personal': return 'border-emerald-500/50 text-emerald-400';
      default: return 'border-white/20 text-gray-300';
    }
  };

  return (
    <div className={`px-4 py-3 rounded-xl shadow-lg bg-[#0a0a0a]/80 backdrop-blur-md border ${getCategoryColor(data.category)} text-white min-w-[150px] transition-transform hover:scale-105`}>
      <Handle type="target" position={Position.Top} className="!bg-aura !w-2 !h-2 border-0" />
      <div className="font-mono text-[10px] uppercase tracking-widest opacity-60 mb-1">
        {data.category || 'Uncategorized'}
      </div>
      <div className="font-medium text-sm leading-snug">
        {data.summary || data.rawText?.substring(0, 30) + '...'}
      </div>
      <Handle type="source" position={Position.Bottom} className="!bg-aura !w-2 !h-2 border-0" />
    </div>
  );
};

const nodeTypes = { custom: CustomNode };

const SynapseGraph = ({ refreshKey }) => {
  const [nodes, setNodes] = useState([]);
  const [edges, setEdges] = useState([]);
  const [isLoading, setIsLoading] = useState(true);

  const fetchGraphData = async () => {
    try {
      setIsLoading(true);
      const API_URL = import.meta.env.VITE_API_URL || 'http://localhost:8080';
      const response = await axios.get(`${API_URL}/api/v1/graph`);
      const { nodes: backendNodes, edges: backendEdges } = response.data;

      // Transform backend nodes to use our custom node type
      const formattedNodes = backendNodes.map(node => ({
        ...node,
        type: 'custom',
        // Optional: Ensure a fallback position if backend sends nulls
        position: node.position || { x: Math.random() * 250, y: Math.random() * 250 }
      }));

      setNodes(formattedNodes);
      setEdges(backendEdges);
    } catch (error) {
      console.error('Error fetching graph data:', error);
    } finally {
      setIsLoading(false);
    }
  };

  useEffect(() => {
    fetchGraphData();
  }, [refreshKey]);

  const onNodesChange = useCallback(
    (changes) => setNodes((nds) => applyNodeChanges(changes, nds)),
    []
  );
  const onEdgesChange = useCallback(
    (changes) => setEdges((eds) => applyEdgeChanges(changes, eds)),
    []
  );

  if (isLoading) {
    return (
      <div className="w-full h-full flex items-center justify-center bg-dark/50 backdrop-blur-sm">
        <div className="text-aura font-mono text-sm animate-pulse tracking-widest">MAPPING SYNAPSE...</div>
      </div>
    );
  }

  return (
    <div className="w-full h-full relative border border-[#1a1a1a] rounded-2xl overflow-hidden shadow-2xl">
      <div className="absolute top-4 left-4 z-10 px-3 py-1 bg-black/50 border border-white/10 rounded-full font-mono text-xs tracking-widest text-[#F5F5F5]/60 backdrop-blur-sm">
        SYNAPSE MAP
      </div>
      <ReactFlow
        nodes={nodes}
        edges={edges}
        onNodesChange={onNodesChange}
        onEdgesChange={onEdgesChange}
        nodeTypes={nodeTypes}
        fitView
        proOptions={{ hideAttribution: true }}
        className="bg-dark"
      >
        <Background color="#1a1a1a" gap={20} size={1} />
        <Controls 
          className="!bg-black/50 !border-white/10 !fill-white/80" 
          showInteractive={false} 
        />
      </ReactFlow>
    </div>
  );
};

export default SynapseGraph;