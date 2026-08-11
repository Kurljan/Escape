package Escape.Trueface.ofDeath;

import java.util.Stack;

public class Inventory {

    private static final int inventorySlots = 6;
    public InventorySlot[] slots; 
    public Stack<String> IDStack;

    public Inventory() {
        slots = new InventorySlot[inventorySlots];
        IDStack = new Stack<String>();
        for (int i = 0; i < inventorySlots; i++) {
            slots[i] = new InventorySlot();
        }
    }

    public InventorySlot getSlot(int index) {
        if (index >= 0 && index < slots.length) {
            return slots[index];
        }
        return null;
    }

    public boolean addStack(ItemStack newStack) {
        Item item = newStack.item;
        int amount = newStack.count;

        if (item.getMaxStack() > 1) {
            for (InventorySlot slot : slots) {
                if (!slot.isEmpty() && slot.getStack().item.getID().equals(item.getID())) { 
                    ItemStack existing = slot.getStack();
                    int space = existing.getRemainingSpace(); 

                    if (space > 0) {
                        int toAdd = Math.min(space, amount);
                        existing.count += toAdd;
                        amount -= toAdd;
                        IDStack.add(item.getID());
                        if (amount <= 0) return true;
                    }
                }
            }
        }

        if (amount > 0) {
            for (InventorySlot slot : slots) {
                if (slot.isEmpty()) {
                    int toPlace = Math.min(item.getMaxStack(), amount);
                    slot.setStack(new ItemStack(item, toPlace));
                    IDStack.add(item.getID());
                    amount -= toPlace;
                    if (amount <= 0) return true;
                }
            }
        }
        return amount < newStack.count; 
    }
    
    public void removeStack(int slotIndex, int count) {
        if (slotIndex < 0 || slotIndex >= slots.length) return;
        ItemStack stack = slots[slotIndex].getStack();

        if (stack != null) {
            stack.count -= count; 
            if (stack.count <= 0) {
                if (!IDStack.isEmpty()) IDStack.remove(stack.item.getID());
                slots[slotIndex].setStack(null);
            }
        }
    }
}