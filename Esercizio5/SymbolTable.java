import java.util.*;

public class SymbolTable {

     Map <String, Integer> OffsetMap = new HashMap <String,Integer>();
     //string : identificatori
     //integer : indirizzo di memoria degli identificatori

	public void insert( String s, int address ) {
    //quando troviamo un nuvoo identificatore
    //inserisce un nuovo elemento (coppia lessema/indirizzo) nella tabella, 
    //se non esiste già un elemento con lo stesso lessema nella tabella
            if( !OffsetMap.containsValue(address) ) 
                OffsetMap.put(s,address);
            else 
                throw new IllegalArgumentException("Reference to a memory location already occupied by another variable");
	}

	public int lookupAddress ( String s ) {
    // dato un lessema, lookupAddressrestituisce l’indirizzo del elemento 
    //della tabella che corrisponde al lessema (e restituisce -1 se non ci 
    //sono elementi della tabella che corrispondono al lessema)
        if( OffsetMap.containsKey(s) ) 
                return OffsetMap.get(s);
            else
                return -1;
	}
}