# Program to sort elements of a list
n = int(input("How many numbers? "))
numbers = []
for i in range(n):
    num = int(input(f"Enter number {i+1}: "))
    numbers.append(num)
print(f"\nOriginal list       : {numbers}")
print(f"Ascending order     : {sorted(numbers)}")
print(f"Descending order    : {sorted(numbers, reverse=True)}")
