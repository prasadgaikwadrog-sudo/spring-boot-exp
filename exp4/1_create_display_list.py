# Program to create and display a list
my_list = []
n = int(input("How many elements? "))
for i in range(n):
    element = input(f"Enter element {i+1}: ")
    my_list.append(element)
print(f"\nCreated List: {my_list}")
print(f"Total elements: {len(my_list)}")
