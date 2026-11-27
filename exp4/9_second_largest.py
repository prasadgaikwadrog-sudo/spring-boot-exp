# Program to find second largest element in a list
n = int(input("How many numbers? "))
numbers = [int(input(f"Enter number {i+1}: ")) for i in range(n)]
unique_numbers = list(set(numbers))
if len(unique_numbers) < 2:
    print("Not enough unique elements to find second largest.")
else:
    unique_numbers.sort(reverse=True)
    print(f"\nList           : {numbers}")
    print(f"Largest        : {unique_numbers[0]}")
    print(f"Second Largest : {unique_numbers[1]}")
