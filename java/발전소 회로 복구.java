import java.util.Arrays;
import java.util.PriorityQueue;

class Solution {
    public int solution(int h, String[] grid, int[][] panels, int[][] seqs) {

        // 길 찾기 문제 = 이동 1초, 엘베 층 이동 |f1 - f2|초 -> 시간 다르니까 일반 큐 대신 우선순위 큐(다익스트라)
        // 엘베(@) 좌표 찾아두고, seqs 돌면서 패널별 선행 조건 비트마스크(prereq)로 묶어두기
        // panel_map[층][행][열] 만들어서 칸 밟을 때 패널 있는지 바로 확인
        // dist[층][행][열][켠 패널 비트]로 최소 시간 기록
        // 상하좌우 1칸(+1초), 엘베 위면 다른 층 이동(+|목표층 - 현재층|초) 돌리다가 모든 패널 비트 다 켜지면 끝

        int k = panels.length;
        int n = grid.length;
        int m = grid[0].length();

        int[] elevator_path = new int[2];
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < m; j++) {
                if (grid[i].charAt(j) == '@') {
                    elevator_path = new int[]{i, j};
                }
            }
        }

        int[] prereq = new int[k];
        for (int i = 0; i < seqs.length; i++) {
            int x = seqs[i][0] - 1;
            int y = seqs[i][1] - 1;
            prereq[y] |= (1 << x);
        }

        int[][] panel_map = new int[n][m];
        for (int i = 0; i < n; i++) {
            Arrays.fill(panel_map[i], -1);
        }
        for (int i = 0; i < k; i++) {
            panel_map[panels[i][1] - 1][panels[i][2] - 1] = i;
        }

        return bfs(h, grid, panels, prereq, panel_map, elevator_path);
    }

    private int bfs(int h, String[] grid, int[][] panels, int[] prereq, int[][] panel_map, int[] elevator_path) {
        int k = panels.length;
        int n = grid.length;
        int m = grid[0].length();
        int target_mask = (1 << k) - 1;

        int[] dr = {0, 0, -1, 1};
        int[] dc = {1, -1, 0, 0};

        int start_f = panels[0][0];
        int start_r = panels[0][1] - 1;
        int start_c = panels[0][2] - 1;
        int start_mask = (prereq[0] == 0) ? 1 : 0;

        if (start_mask == target_mask) return 0;

        int[][][][] dist = new int[h + 1][n][m][1 << k];
        for (int f = 0; f <= h; f++) {
            for (int r = 0; r < n; r++) {
                for (int c = 0; c < m; c++) {
                    Arrays.fill(dist[f][r][c], Integer.MAX_VALUE);
                }
            }
        }

        PriorityQueue<int[]> pq = new PriorityQueue<>((a, b) -> a[4] - b[4]);
        dist[start_f][start_r][start_c][start_mask] = 0;
        pq.offer(new int[]{start_f, start_r, start_c, start_mask, 0});

        while (!pq.isEmpty()) {
            int[] cur = pq.poll();
            int f = cur[0];
            int r = cur[1];
            int c = cur[2];
            int mask = cur[3];
            int cnt = cur[4];

            if (cnt > dist[f][r][c][mask]) continue;
            if (mask == target_mask) return cnt;

            for (int d = 0; d < 4; d++) {
                int nr = r + dr[d];
                int nc = c + dc[d];

                // 조건이 엘베, 판넬 순서, 장애물

                if (nr < 0 || nr >= n || nc < 0 || nc >= m || grid[nr].charAt(nc) == '#') continue;

                int next_mask = mask;
                int p_idx = panel_map[nr][nc];
                if (p_idx != -1 && panels[p_idx][0] == f) {
                    if ((mask & prereq[p_idx]) == prereq[p_idx]) {
                        next_mask |= (1 << p_idx);
                    }
                }

                if (dist[f][nr][nc][next_mask] > cnt + 1) {
                    dist[f][nr][nc][next_mask] = cnt + 1;
                    pq.offer(new int[]{f, nr, nc, next_mask, cnt + 1});
                }
            }

            if (r == elevator_path[0] && c == elevator_path[1]) {
                for (int nf = 1; nf <= h; nf++) {
                    if (nf == f) continue;
                    int next_cnt = cnt + Math.abs(nf - f);
                    if (dist[nf][r][c][mask] > next_cnt) {
                        dist[nf][r][c][mask] = next_cnt;
                        pq.offer(new int[]{nf, r, c, mask, next_cnt});
                    }
                }
            }
        }

        return -1;
    }
}