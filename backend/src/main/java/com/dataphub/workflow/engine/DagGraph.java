package com.dataphub.workflow.engine;

import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import lombok.Data;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * DAG 图结构，提供拓扑排序、环检测、入口节点与后继节点查询。
 *
 * <p>dagJson 格式约定：
 * <pre>
 * {
 *   "nodes": [
 *     {"id":"n1","name":"查询源数据","type":"SQL","configJson":"{...}","dependencies":[]},
 *     {"id":"n2","name":"ETL 处理","type":"ETL","configJson":"{...}","dependencies":["n1"]},
 *     {"id":"n3","name":"AI 分析","type":"AI","configJson":"{...}","dependencies":["n2"]}
 *   ]
 * }
 * </pre>
 * 边（edges）由各节点的 dependencies 推导得出：dep -&gt; node。
 *
 * @author DataHub
 */
@Data
public class DagGraph {

    /** 节点列表 */
    private List<DagNode> nodes;
    /** 边列表，每项为 [from, to] */
    private List<String[]> edges;

    /**
     * 从 dagJson 解析构建 DagGraph，同时根据 dependencies 推导 edges。
     */
    public static DagGraph fromDagJson(String dagJson) {
        DagGraph graph = new DagGraph();
        List<DagNode> nodeList = new ArrayList<>();
        List<String[]> edgeList = new ArrayList<>();

        if (dagJson != null && !dagJson.isEmpty()) {
            JSONObject json = JSONUtil.parseObj(dagJson);
            JSONArray nodesArr = json.getJSONArray("nodes");
            if (nodesArr != null) {
                for (Object item : nodesArr) {
                    nodeList.add(((JSONObject) item).toBean(DagNode.class));
                }
            }
        }

        // 仅当依赖指向真实存在的节点时才建边，避免脏数据干扰入度
        Set<String> idSet = nodeList.stream().map(DagNode::getId).collect(Collectors.toSet());
        for (DagNode node : nodeList) {
            if (node.getDependencies() == null) {
                continue;
            }
            for (String dep : node.getDependencies()) {
                if (idSet.contains(dep)) {
                    edgeList.add(new String[]{dep, node.getId()});
                }
            }
        }

        graph.setNodes(nodeList);
        graph.setEdges(edgeList);
        return graph;
    }

    /**
     * 拓扑排序（Kahn 算法）：计算入度，入度为 0 的入队，逐步移除并释放后继入度。
     *
     * @return 拓扑排序后的节点列表
     */
    public List<DagNode> topologicalSort() {
        Map<String, DagNode> idIndex = new HashMap<>();
        Map<String, Integer> inDegree = new HashMap<>();
        Map<String, List<String>> adjacency = new HashMap<>();
        for (DagNode node : nodes) {
            idIndex.put(node.getId(), node);
            inDegree.put(node.getId(), 0);
            adjacency.put(node.getId(), new ArrayList<>());
        }
        for (String[] edge : edges) {
            adjacency.get(edge[0]).add(edge[1]);
            inDegree.merge(edge[1], 1, Integer::sum);
        }

        Deque<String> queue = new ArrayDeque<>();
        for (Map.Entry<String, Integer> e : inDegree.entrySet()) {
            if (e.getValue() == 0) {
                queue.add(e.getKey());
            }
        }

        List<DagNode> sorted = new ArrayList<>();
        while (!queue.isEmpty()) {
            String id = queue.poll();
            DagNode node = idIndex.get(id);
            if (node != null) {
                sorted.add(node);
            }
            for (String next : adjacency.getOrDefault(id, Collections.emptyList())) {
                if (inDegree.merge(next, -1, Integer::sum) == 0) {
                    queue.add(next);
                }
            }
        }
        return sorted;
    }

    /**
     * 检测是否存在环：拓扑排序后节点数不足则存在环。
     */
    public boolean detectCycle() {
        return topologicalSort().size() < nodes.size();
    }

    /**
     * 返回入口节点（无依赖的节点）。
     */
    public List<DagNode> getEntryNodes() {
        return nodes.stream()
                .filter(n -> n.getDependencies() == null || n.getDependencies().isEmpty())
                .collect(Collectors.toList());
    }

    /**
     * 返回指定节点的后继节点列表。
     */
    public List<DagNode> getSuccessors(String nodeId) {
        Set<String> nextIds = edges.stream()
                .filter(e -> e[0].equals(nodeId))
                .map(e -> e[1])
                .collect(Collectors.toSet());
        return nodes.stream()
                .filter(n -> nextIds.contains(n.getId()))
                .collect(Collectors.toList());
    }

}
