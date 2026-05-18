import React, { useState, useEffect, useCallback } from "react";
import ReactFlow, { Background, applyNodeChanges, applyEdgeChanges, Handle, Position } from "reactflow";
import "reactflow/dist/style.css";
import axios from "axios";
import { Network, Trash2 } from "lucide-react";
import { apiUrl } from "../api";

const CustomNode = ({ data }) => {
  const fullText = data.rawText || data.summary || "";
  const previewText = data.summary || (fullText.length > 42 ? `${fullText.substring(0, 42)}...` : fullText);
  const isDeletable = Boolean(data.onDelete);
  const capturedAt = formatCaptureTime(data.createdAt);

  const getCategoryColor = (category) => {
    switch (category?.toLowerCase()) {
      case "work": return "border-indigo-500/50 text-indigo-400 bg-indigo-500/10 shadow-[0_0_15px_rgba(79,70,229,0.2)]";
      case "insight": return "border-purple-500/50 text-purple-400 bg-purple-500/10 shadow-[0_0_15px_rgba(168,85,247,0.2)]";
      case "urgent": return "border-rose-500/50 text-rose-400 bg-rose-500/10 shadow-[0_0_15px_rgba(225,29,72,0.2)]";
      case "personal": return "border-emerald-500/50 text-emerald-400 bg-emerald-500/10 shadow-[0_0_15px_rgba(16,185,129,0.2)]";
      case "task": return "border-amber-500/50 text-amber-300 bg-amber-500/10 shadow-[0_0_15px_rgba(245,158,11,0.18)]";
      case "done": return "border-cyan-400/50 text-cyan-300 bg-cyan-400/10 shadow-[0_0_15px_rgba(34,211,238,0.18)] opacity-80";
      default: return "border-white/20 text-gray-300 bg-white/5";
    }
  };

  return (
    <div className={`relative px-4 py-3 rounded-2xl glass-panel border backdrop-blur-xl ${getCategoryColor(data.category)} min-w-[180px] max-w-[240px] transition-all duration-300 hover:scale-[1.02] hover:shadow-[0_0_20px_rgba(255,255,255,0.05)] group/node`}>
      <Handle type="target" position={Position.Top} className="!bg-indigo-500 !w-2 !h-2 border-0 opacity-0 relative -top-1" />
      <div className="font-mono text-[9px] uppercase tracking-[0.2em] opacity-80 mb-2 flex items-center justify-between">
        {data.completed ? "Done Task" : data.category || "Uncategorized"}
        <div className="w-1.5 h-1.5 rounded-full bg-current animate-pulse"></div>
      </div>
      <div className="font-medium text-[13px] leading-relaxed text-gray-200" dir="auto">
        {previewText}
      </div>
      {capturedAt && (
        <div className="mt-3 font-mono text-[9px] uppercase tracking-[0.16em] text-white/35">
          {capturedAt}
        </div>
      )}
      {isDeletable && (
        <button
          type="button"
          onClick={(event) => {
            event.stopPropagation();
            data.onDelete?.(data.nodeKind, data.entityId);
          }}
          className="nodrag nopan pointer-events-auto absolute -right-2 -top-2 flex h-7 w-7 items-center justify-center rounded-full border border-red-400/30 bg-black/90 text-red-300 opacity-0 shadow-lg transition-all hover:bg-red-500/20 hover:text-red-100 group-hover/node:opacity-100"
          aria-label="Delete card"
          title="Delete card"
        >
          <Trash2 size={14} />
        </button>
      )}
      {fullText && (
        <div
          role="tooltip"
          className="pointer-events-none absolute left-1/2 top-full z-50 mt-3 hidden w-[320px] -translate-x-1/2 rounded-xl border border-white/10 bg-black/95 p-4 text-sm leading-relaxed text-gray-100 shadow-2xl backdrop-blur-xl group-hover/node:block"
          dir="auto"
        >
          <div className="mb-2 font-mono text-[9px] uppercase tracking-[0.2em] text-white/40">Full Description</div>
          {fullText}
          {capturedAt && (
            <div className="mt-3 border-t border-white/10 pt-3 font-mono text-[10px] uppercase tracking-[0.18em] text-white/40">
              Captured {capturedAt}
            </div>
          )}
        </div>
      )}
      <Handle type="source" position={Position.Bottom} className="!bg-indigo-500 !w-2 !h-2 border-0 opacity-0 relative -bottom-1" />
    </div>
  );
};

const nodeTypes = { custom: CustomNode };

const formatCaptureTime = (value) => {
  if (!value) {
    return "";
  }

  const date = new Date(value);
  if (Number.isNaN(date.getTime())) {
    return "";
  }

  return new Intl.DateTimeFormat(undefined, {
    month: "short",
    day: "numeric",
    hour: "numeric",
    minute: "2-digit"
  }).format(date);
};

const SynapseGraph = ({ refreshKey, onGraphUpdate }) => {
  const [nodes, setNodes] = useState([]);
  const [edges, setEdges] = useState([]);
  const [isLoading, setIsLoading] = useState(true);

  const deleteGraphNode = useCallback(async (nodeKind, entityId) => {
    if (!nodeKind || !entityId) return;

    const nodePrefix = nodeKind === "task" ? "task" : "note";
    const deletePath = nodeKind === "task" ? `/api/v1/tasks/${entityId}` : `/api/v1/graph/notes/${entityId}`;

    try {
      await axios.delete(apiUrl(deletePath));
      const nodeId = `${nodePrefix}-${entityId}`;
      setNodes((currentNodes) => currentNodes.filter((node) => node.id !== nodeId));
      setEdges((currentEdges) => currentEdges.filter((edge) => edge.source !== nodeId && edge.target !== nodeId));
      onGraphUpdate?.();
    } catch {
      alert("I could not delete that card. Please try again.");
    }
  }, [onGraphUpdate]);

  const fetchGraphData = useCallback(async () => {
    try {
      setIsLoading(true);
      const response = await axios.get(apiUrl("/api/v1/graph"));
      const { nodes: backendNodes, edges: backendEdges } = response.data;

      const formattedNodes = backendNodes.map(node => {
        const isTaskNode = node.id?.startsWith("task-");
        const isNoteNode = node.id?.startsWith("note-");
        return {
          ...node,
          type: "custom",
          position: node.position || { x: Math.random() * 300, y: Math.random() * 300 },
          data: {
            ...node.data,
            nodeKind: isTaskNode ? "task" : "note",
            entityId: isTaskNode ? node.id.replace("task-", "") : node.id?.replace("note-", ""),
            onDelete: isTaskNode || isNoteNode ? deleteGraphNode : undefined
          }
        };
      });

      const formattedEdges = backendEdges.map(edge => ({
        ...edge,
        animated: true,
        label: edge.label,
        labelStyle: { fill: "#c7d2fe", fontSize: 10, fontWeight: 600 },
        labelBgStyle: { fill: "rgba(0,0,0,0.7)", fillOpacity: 0.8 },
        style: { stroke: "#6366f1", strokeWidth: 2, opacity: 0.55 }
      }));

      setNodes(formattedNodes);
      setEdges(formattedEdges);
    } catch {
      setNodes([]);
      setEdges([]);
    } finally {
      setIsLoading(false);
    }
  }, [deleteGraphNode]);

  useEffect(() => {
    fetchGraphData();
  }, [refreshKey, fetchGraphData]);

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
      <div className="w-full h-full flex flex-col gap-4 items-center justify-center bg-black/40 backdrop-blur-md rounded-image">
        <Network className="w-8 h-8 text-indigo-500/50 animate-pulse" />
        <div className="text-indigo-400 font-mono text-xs animate-pulse tracking-[0.3em]">MAPPING COGNITION...</div>
      </div>
    );
  }

  return (
    <div className="w-full h-full relative overflow-hidden group">
      <div className="absolute top-24 right-6 z-10 px-4 py-2 bg-cyan-950/30 border border-cyan-300/15 rounded-full font-mono text-[10px] tracking-[0.25em] text-cyan-200/80 backdrop-blur-md shadow-lg">
        DONE TASKS
      </div>
      <ReactFlow
        nodes={nodes}
        edges={edges}
        onNodesChange={onNodesChange}
        onEdgesChange={onEdgesChange}
        nodeTypes={nodeTypes}
        fitView
        proOptions={{ hideAttribution: true }}
        className="bg-transparent"
      >
        <Background color="#ffffff" gap={24} size={1} opacity={0.03} />
      </ReactFlow>
    </div>
  );
};

export default SynapseGraph;
