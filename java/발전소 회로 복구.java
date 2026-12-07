import java.util.*;

class Solution {
    public int solution(int h, String[] grid, int[][] panels, int[][] seqs) {
        int n = grid.length;
        int m = grid[0].length();
        int k = panels.length;
        int inf = 1_000_000_000;

        // 1. 엘리베이터('@') 좌표 찾기
        int er = 0, ec = 0;
        for (int r = 0; r < n; r++) {
            for (int c = 0; c < m; c++) {
                if (grid[r].charAt(c) == '@') {
                    er = r;
                    ec = c;
                }
            }
        }

        // 2. 패널(0 ~ k-1)과 엘리베이터(k) 좌표를 한 배열로 통합
        int[][] pts = new int[k + 1][2];
        for (int i = 0; i < k; i++) {
            pts[i] = new int[]{panels[i][1] - 1, panels[i][2] - 1};
        }
        pts[k] = new int[]{er, ec};

        // 3. 평면(2D) 기준 거점 간 최단 걷기 거리 계산 (BFS)
        int[][] gd = new int[k + 1][k + 1];
        int[] dr = {-1, 1, 0, 0};
        int[] dc = {0, 0, -1, 1};

        for (int i = 0; i <= k; i++) {
            int[][] d = new int[n][m];
            for (int[] row : d) Arrays.fill(row, inf);

            Queue<int[]> q = new ArrayDeque<>();
            d[pts[i][0]][pts[i][1]] = 0;
            q.offer(pts[i]);

            while (!q.isEmpty()) {
                int[] cur = q.poll();
                int r = cur[0], c = cur[1];

                for (int dir = 0; dir < 4; dir++) {
                    int nr = r + dr[dir];
                    int nc = c + dc[dir];

                    if (nr < 0 || nr >= n || nc < 0 || nc >= m) continue;
                    if (grid[nr].charAt(nc) == '#' || d[nr][nc] != inf) continue;

                    d[nr][nc] = d[r][c] + 1;
                    q.offer(new int[]{nr, nc});
                }
            }

            // 다른 거점들까지의 거리만 추출해 기록
            for (int j = 0; j <= k; j++) {
                gd[i][j] = d[pts[j][0]][pts[j][1]];
            }
        }

        // 4. 층 이동 시간까지 포함한 패널 간 실제 최소 이동 비용 계산
        int[][] dist = new int[k][k];
        for (int i = 0; i < k; i++) {
            for (int j = 0; j < k; j++) {
                if (i == j) continue;
                dist[i][j] = inf;

                if (panels[i][0] == panels[j][0]) {
                    dist[i][j] = gd[i][j];
                } else if (gd[i][k] < inf && gd[k][j] < inf) {
                    dist[i][j] = gd[i][k] + Math.abs(panels[i][0] - panels[j][0]) + gd[k][j];
                }
            }
        }

        // 5. 패널별 선행 활성화 조건을 비트마스크로 압축
        int[] pre = new int[k];
        for (int[] s : seqs) {
            pre[s[1] - 1] |= (1 << (s[0] - 1));
        }

        // 6. 비트마스크 DP 초기화 및 출발점(1번 패널 위치) 세팅
        int max = 1 << k;
        int[][] dp = new int[max][k];
        for (int[] row : dp) Arrays.fill(row, inf);

        for (int j = 0; j < k; j++) {
            if (pre[j] == 0) {
                dp[1 << j][j] = dist[0][j];
            }
        }

        // 7. 모든 패널 조합을 순회하며 최단 시간 갱신
        for (int mask = 1; mask < max; mask++) {
            for (int i = 0; i < k; i++) {
                // 현재 i번 패널에 도달할 수 없는 상태면 스킵
                if ((mask & (1 << i)) == 0 || dp[mask][i] == inf) continue;

                for (int j = 0; j < k; j++) {
                    // 이미 켰거나, 선행 조건이 안 맞거나, 갈 수 없는 패널이면 스킵
                    if ((mask & (1 << j)) != 0) continue;
                    if ((mask & pre[j]) != pre[j]) continue;
                    if (dist[i][j] == inf) continue;

                    int nextMask = mask | (1 << j);
                    int nextCost = dp[mask][i] + dist[i][j];
                    if (dp[nextMask][j] > nextCost) {
                        dp[nextMask][j] = nextCost;
                    }
                }
            }
        }

        // 8. 모든 패널이 켜진 상태(max - 1) 중 최소 시간 도출
        int ans = inf;
        for (int i = 0; i < k; i++) {
            ans = Math.min(ans, dp[max - 1][i]);
        }

        return ans < inf ? ans : -1;
    }
}