# Program to find maximum and minimum element in a list
n = int(input("How many numbers? "))
numbers = []
for i in range(n):
    num = float(input(f"Enter number {i+1}: "))
    numbers.append(num)
print(f"\nList    : {numbers}")
print(f"Maximum : {max(numbers)}")
print(f"Minimum : {min(numbers)}")
