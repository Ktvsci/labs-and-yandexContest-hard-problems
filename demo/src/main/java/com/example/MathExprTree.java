package com.example;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.Stack;

public class MathExprTree {

    static class Node {
        char value;
        Node leftChild;
        Node rightChild;

        public Node(char value) {
            this.value = value;
        }

        public Node(char value, Node left, Node right) {
            this.value = value;
            this.leftChild = left;
            this.rightChild = right;
        }
    }

    public static void main(String[] args) throws IOException {
        BufferedReader reader = new BufferedReader(new InputStreamReader(System.in));
        String input = reader.readLine();
        String rpn = toRPN(input);
        //System.out.println("ОПН: " + rpn);
        Node root = buildTree(rpn);
        Tree t = buildTree(root);
        printTree(t);
        printTree(t, "C:\\Users\\4cr4y\\OneDrive\\Desktop\\JavaProg\\demo\\src\\main\\java\\com\\example\\text.txt");


    }

    static void printTree(Tree t, String filename) {
    try (BufferedWriter writer = new BufferedWriter(new FileWriter(filename))) {
        for (int i = 0; i < t.height; i++) {
            for (int j = 0; j < t.width; j++) {
                writer.write(t.canva[i][j]);
            }
            writer.newLine();
        }
    } catch (IOException e) {
        e.printStackTrace();
    }
}


    static Node buildTree(String rpn) {
        Stack<Node> stack = new Stack<>();

        for (char c : rpn.toCharArray()) {
            if (isOperator(c)) {
                Node right = stack.pop();
                Node left = stack.pop();
                Node node = new Node(c, left, right);
                stack.add(node);
            } else {
                stack.add(new Node(c));
            }
        }

        return stack.peek();
    }

    static int precedence(char op) {
        return switch (op) {
            case '+', '-' -> 1;
            case '*', '/' -> 2;
            case '^' -> 3;
            default -> 0;
        };
    }

    static boolean isOperator(char c) {
        return "+-*/^".indexOf(c) != -1;
    }

    static String toRPN(String expr) {
        StringBuilder output = new StringBuilder();
        Stack<Character> stack = new Stack<>();

        for (char c : expr.toCharArray()) {
            if (Character.isWhitespace(c)) {
                continue;
            }
            
            if (Character.isLetterOrDigit(c)) {
                output.append(c);
            } else if (c == '(') {
                stack.push(c);
            } else if (c == ')') {
                while (!stack.isEmpty() && stack.peek() != '(') {
                    output.append(stack.pop());
                }
                
                stack.pop();
            } else if (isOperator(c)) {
                while (!stack.isEmpty() && isOperator(stack.peek())) {
                    char top = stack.peek();
                    if ((isRightAssociative(c) && precedence(top) > precedence(c)) || 
                        (!isRightAssociative(c) && precedence(top) >= precedence(c))) {
                        output.append(stack.pop());
                    } else {
                        break;
                    }
                }
                stack.push(c);
            }
        }

        while (!stack.isEmpty()) {
            char top = stack.pop();
            output.append(top);
        }

        return output.toString();
    }
    
    static boolean isRightAssociative(char op) {
        return op == '^';
    }

    static class Tree{
        int height;
        int width;
        char[][] canva;

        public Tree(int height, int width){
            this.height = height;
            this.width = width;
            canva = new char[height][width];
        }
    }

    static Tree buildTree(Node node){
        if(node == null){
            return new Tree(0, 0);
        }
        
        if(!isOperator(node.value)){
            Tree t = new Tree(1, 1);
            t.canva[0][0] = node.value;
            return t;
        }

        Tree left = buildTree(node.leftChild);
        Tree right = buildTree(node.rightChild);

        int h = Math.max(left.height, right.height) + 2;
        int w = left.width + right.width + 5;

        Tree t = new Tree(h, w);
        for(int i = 0; i < h; i++){
            for(int j = 0; j < w; j++){
                t.canva[i][j] = ' ';
            }
        }

        int leftCenter = findCenter(left.canva[0]);
        t.canva[0][leftCenter] = '.';
        t.canva[1][leftCenter] = '|';
        for(int i = leftCenter + 1; i < left.width; i++){
            t.canva[0][i] = '-';
        }
        t.canva[0][left.width - 1 + 1]= '-';
        t.canva[0][left.width - 1 + 2]= '[';
        t.canva[0][left.width - 1 + 3]= node.value;
        t.canva[0][left.width - 1 + 4]= ']';
        t.canva[0][left.width - 1 + 5]= '-';


        int RightCenter = 0;
        int j = 0;
        for(int i = left.width + 5; i < w; i++ ){
            if(isOperand(right.canva[0][j])){
                t.canva[0][i] = '.';
                t.canva[1][i] = '|';
                break;
            }else if(right.canva[0][j] == '['){
                j += 1;
                t.canva[0][i] = '-';
                t.canva[0][i + 1] = '.';
                t.canva[1][i + 1] = '|';
                break;
            }else{
                t.canva[0][i] = '-';
            }
            j++;
        }


        for (int i = 0; i < left.height; i++)
            for (int k = 0; k < left.width; k++)
                t.canva[i + 2][k] = left.canva[i][k];

        for (int i = 0; i < right.height; i++)
            for (int k = 0; k < right.width; k++)
                t.canva[i + 2][left.width + 5 + k] = right.canva[i][k];
        

        // найти центр левого дерева, знаем его ширину, canva[0][leftCenter] = '.';
        // цикл от i = left center + 1; i < width; дальше [op] дальше для правого;
        // правое присоединяем: 

        return t;
    }

    static int findCenter(char[] arr){
        for(int i = 0; i < arr.length; i++){
            if(arr[i] == '['){
                return i + 1;
            }
        }
        return 0;
    }

    static boolean isOperand(char c){
        return String.valueOf(c).matches("[a-zA-Z]");
    }

    static void printTree(Tree t){
        for(int i = 0; i < t.height; i++){
            for(int j = 0; j < t.width; j++){
                System.out.print(t.canva[i][j]);
            }
            System.out.println();
        }
    }

    
}

