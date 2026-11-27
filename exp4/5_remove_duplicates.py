# Program to remove duplicate elements from a list
n = int(input("How many elements? "))
my_list = []
for i in range(n):
    num = int(input(f"Enter element {i+1}: "))
    my_list.append(num)
unique_list = list(dict.fromkeys(my_list))  # preserves order
print(f"\nOriginal list        : {my_list}")
print(f"List after removing duplicates: {unique_list}")
