import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.Set;
import java.util.Queue;

public class UnionFindSet {
    private final HashMap<Integer, Integer> father = new HashMap<>();

    public UnionFindSet() {}

    public void addElement(int id) {
        father.put(id, id); // 节点father初始化为自身
    }

    // 查找id的根节点
    public int find(int id) {
        int root;
        int curId = id;
        while (curId != father.get(curId)) {
            curId = father.get(curId);
        }
        root = curId;

        // 路径压缩
        curId = id;
        while (root != father.get(curId)) {
            int tempId = curId;
            curId = father.get(curId);
            father.put(tempId, root);
        }
        return root;
    }

    // 合并并查集
    public void union(int id1, int id2) {
        int root1 = find(id1);
        int root2 = find(id2);

        if (root1 != root2) {
            father.put(root1, root2);
        }
    }

    // 判断是否在同一个并查集
    public boolean isSameSet(int id1, int id2) {
        int root1 = find(id1);
        int root2 = find(id2);
        return root1 == root2;
    }

    // 删除边时维护并查集
    public void delete(int id1, int id2, HashMap<Integer, HashSet<Integer>> adjacency) {
        father.put(id1, id1);

        dfs(id2, adjacency);

        // id1 与 id2 不连通
        if (father.get(id1) != id2) {
            dfs(id1, adjacency);
        }
    }

    // DFS并将连通节点的father设置为id
    private void dfs(int id, HashMap<Integer, HashSet<Integer>> adjacency) {
        Queue<Integer> queue = new LinkedList<>();
        Set<Integer> visited = new HashSet<>();
        queue.add(id);
        visited.add(id);
        father.put(id, id);

        // 广度优先搜索
        while (!queue.isEmpty()) {
            int current = queue.poll();
            for (int neighbor : adjacency.get(current)) {
                if (!visited.contains(neighbor)) {
                    visited.add(neighbor);
                    father.put(neighbor, id);
                    queue.add(neighbor);
                }
            }
        }
    }
}
