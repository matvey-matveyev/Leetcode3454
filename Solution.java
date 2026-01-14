import org.junit.jupiter.api.Assertions;

import java.util.*;


class Solution {

    private static class Pair {
        public int left;
        public int right;
        public Pair(int left, int right) {
            this.left = left;
            this.right = right;
        }
        public static Pair of(int left, int right) {
            return new Pair(left, right);
        }

        @Override
        public boolean equals(Object o) {
            if (o == null || getClass() != o.getClass()) return false;
            Pair pair = (Pair) o;
            return left == pair.left && right == pair.right;
        }

        @Override
        public int hashCode() {
            return Objects.hash(left, right);
        }

        @Override
        public String toString() {
            return "[" + left + ".." + right + "]";
        }
    }

    private static class Weight {
        public Pair y;
        public List<Pair> x;
        public long weight;

        public Weight(int yFrom, int yTo, int xFrom, int xTo) {
            this.y = Pair.of(yFrom, yTo);
            this.x = new ArrayList<>(List.of(Pair.of(xFrom, xTo)));
            this.weight = xTo - xFrom;
        }

        public Weight(Weight src) {
            this.y = Pair.of(src.y.left, src.y.right);
            this.x = new ArrayList<>();
            for (Pair p : src.x) {
                this.x.add(Pair.of(p.left, p.right));
            }
            this.weight = src.weight;
        }

        public void addWeight(int xFrom, int xTo) {
            int i = 0;
            Pair wx = null;
            while (i < x.size()) {
                wx = x.get(i);
                if (xFrom > wx.right) {
                    i++;
                    continue;
                }
                if (xTo < wx.left) {
                    x.add(i, Pair.of(xFrom, xTo));
                    weight += xTo - xFrom;
                    return;
                }
                if (xFrom < wx.left) {
                    weight += wx.left - xFrom;
                    wx.left = xFrom;
                }
                while (xTo > wx.right && i < x.size() - 1) {
                    Pair wwx = x.get(i + 1);
                    if (xTo >= wwx.left) {
                        weight += wwx.left - wx.right;
                        wx.right = wwx.right;
                        x.remove(i + 1);
                    } else {
                        weight += xTo - wx.right;
                        wx.right = xTo;
                        return;
                    }
                }
                if (xTo > wx.right) {
                    weight += xTo - wx.right;
                    wx.right = xTo;
                    return;
                } else {
                    return;
                }
            }

            if (xFrom > wx.right) {
                x.add(Pair.of(xFrom, xTo));
                weight += xTo - xFrom;
                return;
            }
        }

        @Override
        public String toString() {
            return "Y: " + y.left + "->" + y.right + "; w: " + weight + "; X: " + x;
        }
    }

    private List<Weight> buildWeights(int[][] squares) {
        List<Weight> weights = new ArrayList<>();

        Arrays.sort(squares, (a, b) -> Integer.compare(a[1], b[1]));

        int wi = 0;
        for (int i = 0; i < squares.length; i++) {
            int[] square = squares[i];

            Weight w = null;
            while (wi < weights.size()) {
                w = weights.get(wi);
                if (w.y.right <= square[1]) {
                    wi++;
                } else {
                    break;
                }
            }
            if (wi >= weights.size()) {
                weights.add(new Weight(square[1], square[1] + square[2], square[0], square[0] + square[2]));
                continue;
            } else {
                if (w.y.left < square[1]) {
                    Weight ow = new Weight(w);
                    ow.y.right = square[1];
                    weights.add(wi, ow);
                    wi++;

                    w.y.left = square[1];
                }
                int wii = wi;
                Weight ww = null;
                while (wii < weights.size()) {
                    ww = weights.get(wii);
                    if (ww.y.left >= square[1] + square[2]) {
                        break;
                    } else {
                        if (ww.y.right <= square[1] + square[2]) {
                            ww.addWeight(square[0], square[0] + square[2]);
                            wii++;
                        } else {
                            Weight nw = new Weight(ww);
                            nw.y.left = square[1] + square[2];
                            weights.add(wii + 1, nw);

                            ww.y.right = square[1] + square[2];
                            ww.addWeight(square[0], square[0] + square[2]);
                            break;
                        }
                    }
                }
                if (ww.y.right < square[1] + square[2]) {
                    weights.add(new Weight(ww.y.right, square[1] + square[2], square[0], square[0] + square[2]));
                }
            }
        }

        return weights;
    }

    public double getY(List<Weight> weights) {
        long totalWeight = 0;
        for (Weight weight : weights) {
            totalWeight += weight.weight * (weight.y.right - weight.y.left);
        }

        double halfWeight = totalWeight / 2.0;
        double w = 0;
        for (int i = 0, n = weights.size(); i < n; i++) {
            Weight weight = weights.get(i);
            double step = weight.weight * (weight.y.right - weight.y.left);
            if (w + step < halfWeight) {
                w += step;
                continue;
            } else if (w + step == halfWeight) {
                return weight.y.right;
            } else {
                double remain = (halfWeight - w) / step;
                return weight.y.left + remain * (weight.y.right - weight.y.left);
            }
        }

        throw new RuntimeException();
    }

    public double separateSquares(int[][] squares) {
        List<Weight> weights = buildWeights(squares);
        return getY(weights);
    }


    public static void main(String[] args) {
        Weight w = new Weight(0, 1, 12, 14);
        w.addWeight(16, 18);
        Assertions.assertEquals(List.of(Pair.of(12, 14), Pair.of(16, 18)), w.x);
        Assertions.assertEquals(4, w.weight);

        w.addWeight(10, 11);
        Assertions.assertEquals(List.of(Pair.of(10, 11), Pair.of(12, 14), Pair.of(16, 18)), w.x);
        Assertions.assertEquals(5, w.weight);

        w.addWeight(9, 10);
        Assertions.assertEquals(List.of(Pair.of(9, 11), Pair.of(12, 14), Pair.of(16, 18)), w.x);
        Assertions.assertEquals(6, w.weight);

        w.addWeight(7, 10);
        Assertions.assertEquals(List.of(Pair.of(7, 11), Pair.of(12, 14), Pair.of(16, 18)), w.x);
        Assertions.assertEquals(8, w.weight);

        w.addWeight(13, 14);
        Assertions.assertEquals(List.of(Pair.of(7, 11), Pair.of(12, 14), Pair.of(16, 18)), w.x);
        Assertions.assertEquals(8, w.weight);

        w.addWeight(13, 15);
        Assertions.assertEquals(List.of(Pair.of(7, 11), Pair.of(12, 15), Pair.of(16, 18)), w.x);
        Assertions.assertEquals(9, w.weight);

        w.addWeight(10, 19);
        Assertions.assertEquals(List.of(Pair.of(7, 19)), w.x);
        Assertions.assertEquals(12, w.weight);

        w = new Weight(0, 1, 12, 14);
        w.addWeight(11, 15);
        Assertions.assertEquals(List.of(Pair.of(11, 15)), w.x);
        Assertions.assertEquals(4, w.weight);

        w = new Weight(0, 1, 12, 14);
        w.addWeight(13, 15);
        Assertions.assertEquals(List.of(Pair.of(12, 15)), w.x);
        Assertions.assertEquals(3, w.weight);

        w = new Weight(0, 1, 12, 14);
        w.addWeight(11, 13);
        Assertions.assertEquals(List.of(Pair.of(11, 14)), w.x);
        Assertions.assertEquals(3, w.weight);

        /// ////////////////////////////////

        Solution s = new Solution();

        List<Weight> weights;

//        weights = s.buildWeights(new int[][]{{0, 0, 1}, {2, 2, 1}});
//        System.out.println(weights);
//
//        weights = s.buildWeights(new int[][]{{0, 0, 2}, {1, 1, 1}});
//        System.out.println(weights);
//        System.out.println();
//
//        weights = s.buildWeights(new int[][] {{1,1,4}, {2,2,2}, {4,2,4}, {4,0,2}, {0,0,2}});
//        System.out.println(weights);
//
//        weights = s.buildWeights(new int[][] {{15,21,2}, {19,21,3}});
//        System.out.println(weights);
//        System.out.println(s.getY(weights));
//
//        weights = s.buildWeights(new int[][] {{15,21,2}, {19,21,3}, {16,19,2}, {18,17,4}, {20,16,2}});
//        System.out.println(weights);

        weights = s.buildWeights(new int[][] {{22,27,5},{27,30,1}});
        System.out.println(weights);
        System.out.println(s.getY(weights));

        weights = s.buildWeights(new int[][] {{22,27,5},{27,30,1},{24,25,2},{26,24,3}});
        System.out.println(weights);
        System.out.println(s.getY(weights));



//        weights = new Solution().separateSquares(new int[][] {{1,1,4}, {2,2,2}, {4,2,4}, {4,0,2}, {0,0,2}});
//        System.out.println(weights);
//        if (weights.equals(Arrays.asList(
//                new Weight(0,1,4),
//                new Weight(1,2,8),
//                new Weight(2,4,10),
//                new Weight(4,5,8),
//                new Weight(5,6,4)
//        ))) {
//            System.out.println("Test passed");
//        } else {
//            System.out.println("Test failed: " + weights);
//        }
    }
}

