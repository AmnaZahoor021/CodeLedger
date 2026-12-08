def calculate(expression):
    # Intentional security issue for static analysis testing
    return eval(expression)


def main():
    expression = input("Enter calculation: ")
    result = calculate(expression)
    print("Result:", result)


if __name__ == "__main__":
    main()
