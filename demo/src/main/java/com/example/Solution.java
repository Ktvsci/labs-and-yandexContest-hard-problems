package com.example;

class Solution {
    static public int maxProfit(int[] prices) {
        int profit = 0;
        int left = 0;
        int right = 0;
        int low = prices[0];
        int idLow = 0;
        
        int cur_profit = 0;
        while(right < prices.length){
            cur_profit = prices[right] - prices[left];
            if(cur_profit > profit){
                profit = cur_profit;
            }

            if(idLow < right){
                left = idLow;
            }

            if(prices[right] < low){
                low = prices[right];
                idLow = right;
            }

            right++;
        }

        
    
        return profit;
    }
}
