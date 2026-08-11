package Escape.Trueface.ofDeath;

public class ItemStack {

    public Item item;
    public int count;

    public ItemStack(Item item, int count) {
        this.item = item;
        this.count = count;
    }

    public Item getItem() { return item; }
    public int getCount() { return count; }
    
    public int getRemainingSpace() {
        return item.getMaxStack() - count;
    }
}