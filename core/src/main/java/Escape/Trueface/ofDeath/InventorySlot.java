package Escape.Trueface.ofDeath;

public class InventorySlot {

    private ItemStack stack;

    public InventorySlot() {
        stack = null;
    }

    public boolean isEmpty() {
        return stack == null;
    }

    public ItemStack getStack() {
        return stack;
    }

    public void setStack(ItemStack s) {
        this.stack = s;
    }

    public void clear() {
        this.stack = null;
    }
}