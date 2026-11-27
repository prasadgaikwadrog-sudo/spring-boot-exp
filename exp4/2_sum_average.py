# Program to find sum and average of list elements
n = int(input("How many numbers? "))
numbers = []
for i in range(n):
    num = float(input(f"Enter number {i+1}: "))
    numbers.append(num)
total = sum(numbers)
average = total / len(numbers)
print(f"\nList    : {numbers}")
print(f"Sum     : {total}")
print(f"Average : {average:.2f}")
