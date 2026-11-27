# Program to search an element in a list
n = int(input("How many elements? "))
my_list = []
for i in range(n):
    num = int(input(f"Enter element {i+1}: "))
    my_list.append(num)
search = int(input("Enter element to search: "))
print(f"\nList: {my_list}")
if search in my_list:
    index = my_list.index(search)
    print(f"Element {search} found at index {index}.")
else:
    print(f"Element {search} NOT found in the list.")
