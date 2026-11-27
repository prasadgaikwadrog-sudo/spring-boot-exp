# Program to merge two lists
n1 = int(input("How many elements in List 1? "))
list1 = [int(input(f"  List1 element {i+1}: ")) for i in range(n1)]
n2 = int(input("How many elements in List 2? "))
list2 = [int(input(f"  List2 element {i+1}: ")) for i in range(n2)]

merged = list1 + list2
print(f"\nList 1  : {list1}")
print(f"List 2  : {list2}")
print(f"Merged  : {merged}")
print(f"Sorted merged: {sorted(merged)}")
