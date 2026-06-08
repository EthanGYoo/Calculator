import java.util.LinkedList;
import java.util.EmptyStackException;
import java.util.Scanner;



/**
Class which runs the calculator based on user input
*/
class Calculator_Proj{
   public static void main(String args[]){
      Calculator c = new Calculator();
      Scanner input = new Scanner(System.in);
      boolean running = true;
      String equation = "";
      
      
      System.out.println("Welcome to my calculator! Type quit to quit at any time.\n");
      
      while (running){
         boolean valid = false;
         
         while (!valid){
            System.out.println("Hello! Please input the equation you would like to calculate: ");
            equation = input.nextLine();
            if (equation.equals("quit")) System.exit(0);
            equation = c.fixFormatting(equation);
            if (!c.hasBalancedParentheses(equation)) System.out.println("Your equation does not have balanced parentheses. Please balance them before inputting your equation.\n");
            else valid = true;
         }
         
         
         System.out.println("Would you like your answer to be a double? Type Y if so (it will be an int by default): ");
         if (equation.equals("quit")) System.exit(0);
         boolean returnDouble = input.nextLine().equals("Y");
         
         System.out.println("Equation: " + equation);
         
         System.out.println("Postfix version of equation: " + c.convertToPostFix(equation));
         if (returnDouble) System.out.println("Solution: " + c.calculateDouble(equation));
         else System.out.println("Solution: " + c.calculateInt(equation));
         
         System.out.println();
      }
   }
}



/**
Calculator class which performs basic functions of a calculator utilizing stacks
*/
class Calculator{
   LinkedStack<String> stack;
   LinkedStack<Double> doubleStack;
   String[][] precedence = {{"+", "-"}, {"*", "/"}, {"^"}};
   
   enum Type {Operator, Operand, LeftP, RightP}
   
   /**
   Constructor method
   */
   public Calculator(){
   }
   
   /**
   Method which fixes formatting to be compatible with the rest of the calculator methods
   */
   public String fixFormatting(String equation){
      String ret = "";
      for (int i = 0; i < equation.length(); i++){
         String c = equation.substring(i, i + 1);
         boolean isOperator = false;
         
         for (String[] j: precedence){
            for (String k: j){
               if (k.equals(c)) isOperator = true;
            }
         }
         if (c.equals("(")) isOperator = true;
         if (c.equals(")")) isOperator = true;
         
         if (isOperator) ret += " " + c + " ";
         else ret += c;
      }
      
      ret = fixSpaces(ret);
      
      return ret;
   }
   
   /**
   Method which is utilized by the fixFormatting method to ensure there aren't too many spaces within the equation String
   */
   public String fixSpaces(String str){
      boolean fixed = true;
      String ret = "";
      
      for (int i = 0; i < str.length() - 1; i++){
         String check = str.substring(i, i + 2);
         if (check.equals("  ")) fixed = false;
         else ret += str.substring(i, i + 1);
      }
      
      ret += str.substring(str.length() - 1);
      
      if (fixed) return ret;
      return fixSpaces(ret);
   }
   
   /**
   Method which checks if the equation has balanced parentheses
   */
   public boolean hasBalancedParentheses(String equation){
      String[] split = equation.split(" ");
      int left = 0;
      int right = 0;
      for (String op: split){
         if (op.equals("(")) left++;
         if (op.equals(")")) right++;
      }
      
      return left == right;
   }
   
   /**
   Method which converts a given equation to Postfix formatting
   */
   public String convertToPostFix(String equation){
      String ret = "";
      String[] split = equation.split(" ");
      stack = new LinkedStack();
      int beforePrecedence = 0;
      int presentPrecedence = 0;
      
      for (String op: split){
         Type type = Type.Operand;
         if (op.equals("(")) type = Type.LeftP;
         if (op.equals(")")) type = Type.RightP;
         for (int i = 0; i < precedence.length; i++){
            for (String j: precedence[i]){
               if (j.equals(op)){
                  type = Type.Operator;
                  presentPrecedence = i;
               }
            }
         }
         
         switch(type){
            case Operand:
               ret += op + " ";
               break;
            case LeftP:
               stack.push(op);
               break;
            case RightP:
               while (!stack.peek().equals("(")){
                  ret += stack.pop() + " ";
               }
               stack.pop();
               break;
            case Operator:
               if (stack.isEmpty()) stack.push(op);
               else{
                  if (stack.peek().equals("(")){
                     stack.push(op);
                  }
                  else{
                     for (int i = 0; i < precedence.length; i++){
                        for (String j: precedence[i]){
                           if (j.equals(stack.peek())) beforePrecedence = i;
                        }
                     }
                     
                     if (presentPrecedence > beforePrecedence) stack.push(op);
                     else{
                        while (presentPrecedence <= beforePrecedence){
                           ret += stack.pop() + " ";
                           
                           if (stack.isEmpty()){
                              stack.push(op);
                              break;
                           }
                           
                           if (stack.peek().equals("(")){
                              stack.push(op);
                              break;
                           }
                           
                           for (int i = 0; i < precedence.length; i++){
                              for (String j: precedence[i]){
                                 if (j.equals(stack.peek())) beforePrecedence = i;
                              }
                           }
                        }
                     }
                  }
               }
               break;
         }
      }
      
      while (!stack.isEmpty()) ret += stack.pop() + " ";
      
      return ret;
   }
   
   /**
   Method which evaluates a given Postfix
   */
   public double evaluatePostFix(String postFix){
      String[] split = postFix.split(" ");
      doubleStack = new LinkedStack();
      
      for (String op: split){
         Type type = Type.Operand;
         for (int i = 0; i < precedence.length; i++){
            for (int j = 0; j < precedence[i].length; j++){
               if (precedence[i][j].equals(op)) type = Type.Operator;
            }
         }
         
         switch(type){
            case Operand:
               doubleStack.push(Double.parseDouble(op));
               break;
            case Operator:
               double num2 = doubleStack.pop();
               double num1 = doubleStack.pop();
               
               if (op.equals("+")) doubleStack.push(num1 + num2);
               if (op.equals("-")) doubleStack.push(num1 - num2);
               if (op.equals("*")) doubleStack.push(num1 * num2);
               if (op.equals("/")) doubleStack.push(num1 / num2);
               if (op.equals("^")) doubleStack.push(Math.pow(num1, num2));
               break;
         }
         
      }
      
      return doubleStack.pop();
   }
   
   /**
   Method which returns a double calculation to the given equation
   */
   public double calculateDouble(String equation){
      return evaluatePostFix(convertToPostFix(equation));
   }
   
   /**
   Method which returns an int calculation to the given equation
   */
   public int calculateInt(String equation){
      return (int) calculateDouble(equation);
   }

}

/**
Interface ZoStack which contains all the methods needed for class LinkedStack
*/
interface ZoStack<E>{
   boolean isEmpty();
   E push(E o);
   E pop();
   E peek();
}



/**
Class Linked Stack which utilizes a LinkedList to perform as a stack data structure
*/
class LinkedStack<E> implements ZoStack<E>{
   LinkedList<E> stack;

   /**
   Constructor method for a Linked Stack
   */
   public LinkedStack(){
      stack = new LinkedList<E>();
   }
   
   /**
   Returns whether the stack is empty or not
   */
   public boolean isEmpty(){
      try{
         return stack.getFirst() == null;
      }
      catch(Exception NoSuchElementException){
         return true;
      }
   }
   
   /**
   Pushes an element onto the top of the stack
   */
   public E push(E o){
      stack.add(o);
      return o;
   }
   
   /**
   Pops the element from the top of the stack
   */
   public E pop(){
      if (isEmpty()) throw new EmptyStackException();
      E ret = stack.getLast();
      stack.removeLast();
      return ret;
   }
   
   /**
   Returns the element at the top of the stack without removing it from the stack
   */
   public E peek(){
      return stack.getLast();
   }
}