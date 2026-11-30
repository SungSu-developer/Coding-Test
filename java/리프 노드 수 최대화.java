class Solution {
    public int solution(int dist_limit, int split_limit) {
        // dfs로 층마다 2,3으로 분배하고 남은 dist_limit이 별로 안남았다면 몇개 노드라도 나누는 식으로 전략을 짤 수 있을 것 같다.
        
        if (dist_limit == 0) {
            return 1;
        }

        return dfs(1, 0, split_limit, dist_limit, 1, 1);
    }

    private int dfs(int leaf_cnt, int dist_cnt, int split_limit, int dist_limit, int bunbedo, int prenode) {
        int max_leaf = leaf_cnt;

        if (dist_cnt == dist_limit) {
            return max_leaf;
        }

        for (int curleaf = 2; curleaf <= 3; curleaf++) {
            int next_bunbedo =  bunbedo * curleaf;
            if (next_bunbedo > split_limit) {
                break;
            }

            int remain_dist = dist_limit - dist_cnt;

            if (prenode <= remain_dist) {
                int next_prenode = prenode * curleaf;
                int next_leaf_cnt = leaf_cnt - prenode + next_prenode;
                int res = dfs(next_leaf_cnt, dist_cnt + prenode, split_limit, dist_limit, next_bunbedo, next_prenode);
                max_leaf = Math.max(max_leaf, res);
            } else {
                int next_leaf_cnt = leaf_cnt - remain_dist + (remain_dist * curleaf);
                max_leaf = Math.max(max_leaf, next_leaf_cnt);
            }
        }

        return max_leaf;
    }
}