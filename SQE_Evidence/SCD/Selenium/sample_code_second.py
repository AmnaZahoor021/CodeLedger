def calculate_discount(price, discount):
    final_price = price - (price * discount / 100)
    return final_price


def main():
    price = 1000
    discount = 15

    result = calculate_discount(price, discount)
    print("Final price:", result)


if __name__ == "__main__":
    main()
