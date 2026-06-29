/*
 * PrefixToPostfix.java
 * 
 * Author: Jacob Parsky
 * Course: Data Structures
 * Date: 6.23.26
 *
 * This program reads a file containing prefix expressions, converts them to postfix expressions,
 * and writes the results to an output file. It handles errors such as invalid characters,
 * stack overflow, and invalid expressions.
 *
 * Usage: java PrefixToPostfix <input file> <output file>
*/

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.PrintWriter;
import java.io.IOException;

public class PrefixToPostfix {

    // Main method to handle command-line arguments and initiate the conversion process
    public static void main(String[] args) {
        // Check for correct number of command-line arguments
        if (args.length != 2) {
            System.out.println("Usage: java PrefixToPostfix <input file> <output file>");
            return;
        }
        // Attempt to read from the input file and write to the output file
        try {
            BufferedReader input = new BufferedReader(new FileReader(args[0]));
            PrintWriter output = new PrintWriter(new FileWriter(args[1]));

            PrefixToPostfix converter = new PrefixToPostfix();
            converter.convertPrefixToPostfix(input, output);

            input.close();
            output.close();
        }
        // Handle file-related exceptions
        catch (IOException e) {
            System.out.println("File error: " + e.getMessage());
        }
    }

    // Method to convert prefix expressions to postfix and write results to output
    public void convertPrefixToPostfix(BufferedReader input, PrintWriter output) throws IOException {
        String line;
        int lineNum = 0;

        // Read the file line by line
        while ((line = input.readLine()) != null) {
            lineNum++;

            // Print the line number and the line content to the output file
            output.println("Line " + lineNum);
            output.println("Prefix: " + line);

            // New stack for each line
            Stack<String> stack = new Stack<>(line.length());

            // Flag to track if the line is valid and if it contains any expression
            boolean lineIsValid = true;
            boolean hasExpression = false;

            // Process this line character by character
            for (int i = line.length() - 1; i >= 0; i--) {
                char ch = line.charAt(i);

                // Ignore spaces and tabs
                if ((ch == ' ') || (ch == '\t')) {
                    continue;
                }

                // Mark that we have encountered an expression character
                hasExpression = true;

                // If letter (operand)
                if ((ch >= 'A' && ch <= 'Z') ||
                        (ch >= 'a' && ch <= 'z')) {

                    // Push operands onto the stack
                    if (!stack.push(String.valueOf(ch))) {
                        output.println("Error: Stack overflow on line " + lineNum);
                        lineIsValid = false;
                        break;
                    }
                }

                // If operator
                else if (ch == '+' || ch == '-' || ch == '*' ||
                        ch == '/' || ch == '$') {

                    // Make sure the operator has two operands
                    if (stack.size() < 2) {
                        output.println("Error: Invalid expression on line " + lineNum);
                        lineIsValid = false;
                        break;
                    }

                    // Pop the two operands and combine them with the operator
                    String oper1 = stack.pop();
                    String oper2 = stack.pop();

                    String hold = "" + oper1 + oper2 + ch;

                    // Push the combined string back onto the stack
                    if (!stack.push(hold)) {
                        output.println("Error: Stack overflow on line " + lineNum);
                        lineIsValid = false;
                        break;
                    }

                }

                // If unknown character
                else {
                    output.println("Error: Invalid character '" + ch + "' on line " + lineNum);

                    // Mark the line as invalid and stop processing it
                    lineIsValid = false;
                    break;
                }
            }

            // Skip empty or whitespace-only lines
            if (!hasExpression) {
                output.println("Error: No expression found on line " + lineNum);
                output.println();
                continue;
            }

            // If the line is valid, check the stack for the final result
            if (lineIsValid) {
                if (stack.size() == 1) {
                    output.println("Postfix: " + stack.pop());

                    // If there is more than one item left on the stack, it's an error
                } else if (stack.size() > 1) {
                    output.println("Error: Too many operands on line " + lineNum);
                } else {
                    output.println("Error: Invalid expression on line " + lineNum);
                }
            }
            output.println();
        }
    }

    // Custom stack implementation using an array
    public static class Stack<T> {

        // Array to hold stack elements and index of the top element
        private Object[] stack;
        private int top;

        // Constructor to initialize the stack with a specified size
        public Stack(int size) {
            stack = new Object[size];
            top = -1;
        }

        // Method to push a value onto the stack, with overflow check
        public boolean push(T value) {
            if (top < stack.length - 1) {
                stack[++top] = value;
                return true;
            } else {
                return false;
            }
        }

        // Method to pop a value from the stack, with underflow check
        @SuppressWarnings("unchecked")
        public T pop() {
            if (top >= 0) {
                T value = (T) stack[top];
                stack[top] = null;
                top--;
                return value;
            }
            return null;
        }

        // Method to peek at the top value of the stack without removing it
        @SuppressWarnings("unchecked")
        public T peek() {
            if (top >= 0) {
                return (T) stack[top];
            }
            return null;
        }

        // Method to check if the stack is empty
        public boolean isEmpty() {
            return top == -1;
        }

        // Method to get the current size of the stack
        public int size() {
            return top + 1;
        }
    }
}