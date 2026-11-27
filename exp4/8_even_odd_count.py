# Program to count even and odd numbers in a list
n = int(input("How many numbers? "))
numbers = [int(input(f"Enter number {i+1}: ")) for i in range(n)]
even = [x for x in numbers if x % 2 == 0]
odd  = [x for x in numbers if x % 2 != 0]
print(f"\nList         : {numbers}")
print(f"Even numbers : {even}  (Count: {len(even)})")
print(f"Odd numbers  : {odd}  (Count: {len(odd)})")
