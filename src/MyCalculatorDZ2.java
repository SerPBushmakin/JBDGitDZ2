import java.util.Scanner;                                                       //импортируем класс Scanner для получения ввода с клавиатуры

public class MyCalculatorDZ2 {
    public static void main(String[] args) {
        System.out.println("Вы находитесь в программе Консольный калькулятор.");
        System.out.println("Калькулятор работает только с целыми числами.");
        System.out.println("Вводимое число должно быть в диапазоне от от -2147483648 до 2147483647.");
        System.out.println("Калькулятор выполняет простые математические операции с двумя числами:");
        System.out.println("                                             - Сложение " + "'" + "+" + "'");
        System.out.println("                                             - Вычитание " + "'" + "-" + "'");
        System.out.println("                                             - Умножение " + "'" + "*" + "'");
        System.out.println("                                             - Деление " + "'" + "/" + "'");
        System.out.println("Пример ввода выражения: " + "45+78");
        System.out.println("При некорректном вводе калькулятор отобразит ошибку.");
        System.out.println("Результат выражения при отсутствии ошибок выводится в виде вещественного числа.");
        System.out.println("Для выхода из калькулятора наберите exit.\n ");

        Scanner in = new Scanner(System.in);                                //Для создания объекта Scanner в его конструктор передается объект System.in.
        // После этого мы можем получать вводимые значения.
        Calculator calculator = new Calculator();
        ExpressionValidator validator = new ExpressionValidator();
        do {
            System.out.println("");
            System.out.println("Введите выражение:");
            String input = in.nextLine().trim();                                       // метод next() считывает введенную с клавиатуры строку до первого пробела
            if (input.equals("exit")) {                                     //Метод equals() – сравнивает строку с указанным объектом.
                //Если значение введенной строки эквивалентно exit, то происходит
                //выход из цикла вычисления
                System.out.println("Выход...");
                break;
            }
            String[] parts = ExpressionValidator.validateExpression(input);
            if (parts == null) {
                // Ошибка валидации, попросим повторить ввод
                continue;
            }
            int val1 = Integer.parseInt(parts[0]);
            int val2 = Integer.parseInt(parts[2]);
            OperationType symbol = OperationType.fromSymbol(parts[1]);

            if (symbol == null) {
                System.out.println("Ошибка: неизвестный оператор.");
                continue;
            }
            try {
                float result = calculator.calculate(val1, val2, symbol);
                System.out.println("Результат: " + result);
            } catch (ArithmeticException e) {
                System.out.println("Ошибка при вычислении: " + e.getMessage());
            } catch (Exception e) {
                System.out.println("Произошла ошибка: " + e.getMessage());
            }

        }while (true) ;

        in.close();
    }
}

enum OperationType {                                                               // перечисление, представляющее типы поддерживаемых операций
    SUM("+"),                                                               // константа для операции сложения, связанная с символом "+"
    SUB("-"),                                                          // константа для операции вычитания с символом "-"
    MUL("*"),                                                          // константа для операции вычитания с символом "-"
    DIV("/");                                                            // константа для операции деления с символом "/"
//Каждая константа фактически является объектом OperationType с полем symbol, которое задаётся через конструктор

    private final String symbol; // Это приватное, неизменяемое (final) строковое поле, хранящее символ, который ассоциирован с каждым типом операции

    OperationType(String symbol) { // Конструктор вызывается для каждой константы, инициализируя поле symbol
        this.symbol = symbol;
    }

    public String getSymbol() { // метод позволяет получить строковое представление операции
        return symbol;
    }

    public static OperationType fromSymbol(String symbol) {                         //Метод принимает один параметр — строку symbol,
        // и возвращает объект типа OperationType
        for (OperationType type : OperationType.values()) {                         //Метод OperationType.values() возвращает массив всех констант перечисления OperationType
            //Через цикл for функция перебирает каждую константу типа OperationType
            if (type.getSymbol().equals(symbol)) {                                  //Для каждой константы вызывается метод getSymbol(), который должен вернуть строковый символ,
                // связанный с данной операцией
                return type;                                                        //Если символ, возвращённый getSymbol(), совпадает с параметром symbol,
                // функция возвращает найденную константу OperationType
            }
        }
        throw new IllegalArgumentException("Неподдерживаемая операция: " + symbol); //Если ни одна константа не совпала по символу,
        // выбрасывается исключение IllegalArgumentException с сообщением об ошибке,
        // которое содержит недопустимый символ.
    }
}

abstract class Operation {                          //абстрактный класс, представляющий операцию
    protected int operand1;
    protected int operand2;

    public Operation(int operand1, int operand2) {
        this.operand1 = operand1;
        this.operand2 = operand2;
    }

    public abstract float calculate();
}

class Sum extends Operation {                       // класс представляющий операцию сложения
    public Sum(int operand1, int operand2) {
        super(operand1, operand2);
    }

    @Override
    public float calculate() {
        return operand1 + operand2;
    }
}

class Sub extends Operation {                       // класс представляющий операцию вычитания
    public Sub(int operand1, int operand2) {
        super(operand1, operand2);
    }

    @Override
    public float calculate() {
        return operand1 - operand2;
    }
}

class Mul extends Operation {                       // класс представляющий операцию умножения
    public Mul(int operand1, int operand2) {
        super(operand1, operand2);
    }

    @Override
    public float calculate() {
        return operand1 * operand2;
    }
}

class Div extends Operation {                       // класс представляющий операцию деления
    public Div(int operand1, int operand2) {
        super(operand1, operand2);
    }

    @Override
    public float calculate() {
        if (operand2 == 0) {
            throw new ArithmeticException("Ошибка - деление на 0");// вывод ошибки, если происходит деление на ноль
        }
        return (float) operand1 / operand2;
    }
}

class Calculator {              //результат операции на основе переданных операндов и типа операции
    //          operand1 Первый операнд.
    //          operand2 Второй операнд.
    //          operationType Тип операции (OperationType).
    public float calculate(int operand1, int operand2, OperationType operationType) {
        Operation operation;

        switch (operationType) {
            case SUM:
                operation = new Sum(operand1, operand2);
                break;
            case SUB:
                operation = new Sub(operand1, operand2);
                break;
            case MUL:
                operation = new Mul(operand1, operand2);
                break;
            case DIV:
                operation = new Div(operand1, operand2);
                break;
            default:
                throw new IllegalArgumentException("Неподдерживаемая операция: " + operationType);// вывод ошибки, если тип операции не поддерживается
        }

        return operation.calculate();
    }
}

class ExpressionValidator {

    /**
     * Проверяет и парсит выражение формата "[целое число][оператор][целое число]"
     *
     * @param input строка
     * @return массив из {operand1, operatorSymbol, operand2} или null при ошибке
     */
    public static String[] validateExpression(String input) {
        if (input == null || input.isEmpty()) {
            System.out.println("Ошибка: пустая строка.");
            return null;
        }

        // Перебираем операторы, пытаемся разбить строку на два операнда по одному оператору
        for (OperationType op : OperationType.values()) {
            String symbol = op.getSymbol();

            // Для корректной работы с отрицательными числами ищем оператор после первой цифры (чтобы не сломать -15+29)
            int index = findOperatorIndex(input, symbol);
            if (index > 0) {
                String left = input.substring(0, index).trim();
                String right = input.substring(index + 1).trim();

                // Проверяем, что оба операнда — целые числа
                if (!isInteger(left)) {
                    System.out.println("Ошибка: левый операнд не является целым числом.");
                    return null;
                }
                if (!isInteger(right)) {
                    System.out.println("Ошибка: правый операнд не является целым числом.");
                    return null;
                }

                return new String[] {left, symbol, right};
            }
        }
        System.out.println("Ошибка: неправильный формат выражения или оператор.");
        return null;
    }

    // Метод ищет индекс оператора в строке с учётом возможных отрицательных чисел
    private static int findOperatorIndex(String input, String operatorSymbol) {
        // Начинаем поиск с позиции 1, чтобы не спутать минус в начале числа с оператором
        for (int i = 1; i < input.length(); i++) {
            if (input.substring(i, i + operatorSymbol.length()).equals(operatorSymbol)) {
                return i;
            }
        }
        return -1;
    }

    // Проверка, что строка является целым числом с учётом знака
    private static boolean isInteger(String s) {
        if (s == null || s.isEmpty())
            return false;
        int start = 0;
        if (s.charAt(0) == '-') {
            if (s.length() == 1) {
                return false;
            }
            start = 1;
        }
        for (int i = start; i < s.length(); i++) {
            if (!Character.isDigit(s.charAt(i))) {
                return false;
            }
        }
        return true;
    }
}