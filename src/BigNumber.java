import java.util.Arrays;

public class BigNumber {
    private long[] binary;
    private byte[] BCD;
    private boolean negative;

    public BigNumber(String number) {
        this.BCD = numberToBCD(number);
        this.binary = doubleDabble(this.BCD);
    }

    public BigNumber(long number) {
        this.BCD = numberToBCD(Long.toString(number));
        this.binary = doubleDabble(this.BCD);
        this.negative = number < 0;
    }

    public BigNumber(BigNumber number) {
        this.BCD = numberToBCD(number.toUnsignedString());
        this.binary = doubleDabble(this.BCD);
        this.negative = number.isNegative();
    }

    private byte[] numberToBCD(String number) {
        if(number.charAt(0) == '-') {
            number = number.substring(1);
            this.negative = true;
        }

        byte[] BCD = new byte[number.length()];

        for (int i = 0; i < number.length(); i++) {
            BCD[i] = Byte.valueOf(String.valueOf(number.charAt(i)));
        }

        return BCD;
    }

    private byte[] doubleDabble(long[] binary) {
        if (binary.length == 0) { // if array is length 0 create a new one
            this.binary = new long[1];
            this.binary[0] = 0;

            binary = this.binary;
        }

        byte[] BCD = new byte[((binary.length * 64) - 4) / 2 + 1]; // Maximum possible size
        int binaryArrayIndex = binary.length - 1;
        int bitPosition = 63;
        boolean isComplete = false;
        boolean hasOverflown = false;

        while(!isComplete) {
            if((binary[binaryArrayIndex] & (1L << bitPosition)) == (1L << bitPosition)) {
                hasOverflown = true;
            }

            for (int i = 0; i < BCD.length; i++) {
                boolean isOverflowing = hasOverflown;
                hasOverflown = false;

                if(BCD[i] >= 5) {
                    BCD[i] += 3;
                }

                if((BCD[i] & 8) == 8) {
                    hasOverflown = true;
                }

                BCD[i] <<= 1;

                BCD[i] &= 0b00001111; // remove any bits that exceed the limit

                if(isOverflowing) {
                    BCD[i] |= 1;
                }
            }
            
            bitPosition--;

            if(bitPosition == -1) {
                binaryArrayIndex--;
                bitPosition = 63;
            }

            hasOverflown = false;

            if(binaryArrayIndex == -1 && bitPosition == 63) {
                isComplete = true;
            }
        }

        int numberOfTrimsNeeded = 0;
        for (int i = BCD.length - 1; i >= 0; i--) {
            if(BCD[i] == 0) {
                numberOfTrimsNeeded++;
            } else {
                break;
            }
        }

        // Trim the array to the actual size
        return Arrays.copyOf(BCD, BCD.length - numberOfTrimsNeeded);
    }

    private long[] doubleDabble(byte[] BCD) {
        long[] binaryArray = new long[(BCD.length * 8) / 64 + 1]; // Maximum possible size
        int binaryArrayIndex = 0;
        int bitPosition = 0;
        boolean isComplete = false;
        boolean hasOverflown = false;

        while(!isComplete) {
            for (int i = 0; i < BCD.length; i++) {
                boolean isOverflowing = hasOverflown;
                hasOverflown = false;

                if((BCD[i] & 1) == 1) {
                    hasOverflown = true;
                }

                BCD[i] >>>= 1;

                if(isOverflowing) {
                    BCD[i] |= 8;
                }

                if(BCD[i] >= 8) {
                    BCD[i] -= 3;
                }
            }

            if(hasOverflown) {
                binaryArray[binaryArrayIndex] |= (1L << bitPosition);
                hasOverflown = false;
            }

            bitPosition++;

            if(bitPosition == 64) {
                binaryArrayIndex++;
                bitPosition = 0;
            }

            isComplete = true;
            for (byte b : BCD) {
                isComplete &= (b == 0);
            }
        }

        // Trim the array to the actual size but not destroy it
        return Arrays.copyOf(binaryArray, binaryArrayIndex + (bitPosition > 0 ? 1 : 0));
    }

    //#region converters

    @Override
    public String toString() {
        String number = "";
        byte[] BCD = doubleDabble(this.binary);

        for (int i = 0; i < BCD.length; i++) {
            number = String.valueOf(BCD[i]) + number;
        }

        if(isNegative()) {
            return "-" + number;
        }

        if (number.equals("")) {
            return "0";
        }

        return number;
    }

    public String toUnsignedString() {
        String number = "";
        for (int i = 0; i < BCD.length; i++) {
            number = String.valueOf(BCD[i]) + number;
        }
        return number;
    }

    public String[] toBinary() {
        String[] binary = new String[this.binary.length];
        for (int i = binary.length - 1; i >= 0 ; i--) {
            binary[i] = Long.toBinaryString(this.binary[binary.length - 1 - i]);

            // add leading zeros
            while(binary[i].length() < 64 && i != 0) {
                binary[i] = "0" + binary[i];
            }
        }
        return binary;
    }

    //#endregion

    //#region getters

    public boolean isNegative() {
        return this.negative;
    }

    public boolean isZero() {
        for (long l : this.binary) {
            if (l != 0) {
                return false;
            }
        }
        return true;
    }

    //#endregion


    //#region comparison operations

    public boolean equals(BigNumber number) {
        if (this.isZero() && number.isZero()) {
            return true;
        }

        if (this.isNegative() != number.isNegative()) {
            return false;
        }

        if (this.binary.length != number.binary.length) {
            return false;
        }

        for (int i = 0; i < this.binary.length; i++) {
            if (this.binary[i] != number.binary[i]) {
                return false;
            }
        }

        return true;
    }


    public boolean isLessThan(BigNumber number) {
        if (this.isZero() && number.isZero()) {
            return false;
        }

        if (this.isNegative() && !number.isNegative()) {
            return true;
        }

        if (!this.isNegative() && number.isNegative()) {
            return false;
        }

        if (this.binary.length < number.binary.length) {
            return !this.isNegative();
        } else if (this.binary.length > number.binary.length) {
            return this.isNegative();
        }

        for (int i = this.binary.length - 1; i >= 0; i--) {
            if (this.binary[i] < number.binary[i]) {
                return !this.isNegative();
            } else if (this.binary[i] > number.binary[i]) {
                return this.isNegative();
            }
        }

        return false;
    }


    public boolean isGreaterThan(BigNumber number) {
        if (this.isZero() && number.isZero()) {
            return false;
        }

        if (this.isNegative() && !number.isNegative()) {
            return false;
        }

        if (!this.isNegative() && number.isNegative()) {
            return true;
        }

        if (this.binary.length > number.binary.length) {
            return !this.isNegative();
        } else if (this.binary.length < number.binary.length) {
            return this.isNegative();
        }

        for (int i = this.binary.length - 1; i >= 0; i--) {
            if (this.binary[i] > number.binary[i]) {
                return !this.isNegative();
            } else if (this.binary[i] < number.binary[i]) {
                return this.isNegative();
            }
        }

        return false;
    }

    public boolean isAbsolutelyLesserThan(BigNumber number) {
        if (this.binary.length < number.binary.length) {
            return true;
        } else if (this.binary.length > number.binary.length) {
            return false;
        }

        for (int i = this.binary.length - 1; i >= 0; i--) {
            if (this.binary[i] < number.binary[i]) {
                return true;
            } else if (this.binary[i] > number.binary[i]) {
                return false;
            }
        }

        return false;
    }

    public boolean isAbsolutelyGreaterThan(BigNumber number) {
        if (this.binary.length > number.binary.length) {
            return true;
        } else if (this.binary.length < number.binary.length) {
            return false;
        }

        for (int i = this.binary.length - 1; i >= 0; i--) {
            if (this.binary[i] > number.binary[i]) {
                return true;
            } else if (this.binary[i] < number.binary[i]) {
                return false;
            }
        }

        return false;
    }

    //#endregion


    //#region operations

    //#region add and subtract

    public BigNumber addOne() {
        for(int i = 0; i < this.binary.length; i++) {
            if(!negative) { // positive
                if (binary[i] != ~0L) {
                    binary[i]++;
                    return this;
                }
    
                binary[i] = 0;
                if (i == this.binary.length - 1) { // add a new index if we are at the end
                    binary = Arrays.copyOf(binary, binary.length + 1);
                    binary[i+1] = 1;
                    return this;
                }
            } else { // negative
                if (binary[i] != 0) { // check if number is 1 if yes then == 0 -> positive
                    if (this.binary.length == 1 && binary[0] == 1) {
                        negative = false;
                    }
                    binary[i]--;

                    if (i == this.binary.length - 1 && binary[i] == 0) { // if we are at the end and the last index is 0 then remove it
                        binary = Arrays.copyOf(binary, binary.length - 1);
                    }
                    return this;
                }

                binary[i] = ~0L;
            }
        }

        if (negative && binary[binary.length - 1] == ~0L) { // if all binaries = 0 then become 1
            for (int i = 1; i < binary.length; i++) {
                binary[i] = 0;
            }

            binary[0] = 1;
            binary = Arrays.copyOf(binary, 1); // keep only the first index

            negative = false;
        }

        return this;
    }


    public BigNumber subOne() {
        for(int i = 0; i < this.binary.length; i++) {
            if(!negative) { // positive
                if (binary[i] != 0) {
                    binary[i]--;
                    if (i == this.binary.length - 1 && binary[i] == 0) { // if we are at the end and the last index is 0 then remove it
                        binary = Arrays.copyOf(binary, binary.length - 1);
                    }
                    return this;
                }

                binary[i] = ~0L;
            } else { // negative
                if (binary[i] != ~0L) { // check if number is 0 if yes then == 1 -> positive
                    if (this.binary.length == 1 && binary[0] == 0) {
                        negative = false;
                    }
                    binary[i]++;
                    return this;
                }

                binary[i] = 0;
            }
        }

        if (!negative && binary[binary.length - 1] == ~0L) { // if all binaries = 0 then become 1
            for (int i = 1; i < binary.length; i++) {
                binary[i] = 0;
            }

            binary[0] = 1;
            binary = Arrays.copyOf(binary, 1); // keep only the first index

            negative = true;
        }

        return this;
    }


    public BigNumber add(BigNumber additive) { //TODO: optimize
        if (additive.isZero()) {
            return this;
        }

        if (this.isZero()) {
            this.binary = additive.binary;
            this.BCD = additive.BCD;
            this.negative = additive.isNegative();
            return this;
        }

        BigNumber smallest = this.isLessThan(additive) ? this : additive;

        BigNumber largest = this.isLessThan(additive) ? additive : this;

        while (!smallest.isZero()) {
            largest.addOne();
            if (smallest.isNegative()) {
                smallest.addOne();
            } else {
                smallest.subOne();
            }
        }

        return largest;
    }


    public BigNumber add(long additive) { //TODO: optimize
        while (additive != 0) {
            if (additive > 0) {
                this.addOne();
                additive--;
            } else {
                this.subOne();
                additive++;
            }
        }

        return this;
    }


    public BigNumber optimizedAdd(BigNumber additive) {
        if (additive.isZero()) { // return this if additive is zero
            return this;
        }

        if (this.isZero()) { // return the other number if this is zero
            this.binary = additive.binary;
            this.BCD = additive.BCD;
            this.negative = additive.isNegative();
            return this;
        }

        if (this.isNegative() != additive.isNegative()) { // if signs are different use optimizedSub
            return this.optimizedSub(additive);
        }

        BigNumber smallest = this.isAbsolutelyLesserThan(additive) ? this : additive;
        BigNumber largest = this.isAbsolutelyLesserThan(additive) ? additive : this;

        long[] smallBinary = Arrays.copyOf(smallest.binary, smallest.binary.length);
        long[] largeBinary = Arrays.copyOf(largest.binary, largest.binary.length);

        for (int i = 0; i < smallBinary.length; i++) {
            for (int bit = 0; bit < 64; bit++) {
                if (smallBinary[i] == 0) { // skip rest of the binary
                    break;
                }

                if ((smallBinary[i] & (1L << bit)) == 0) { // continue to next bit if 0
                    continue;
                }

                if ((largeBinary[i] & (1L << bit)) == 0) { // add bit if not present in largest
                    largeBinary[i] |= (1L << bit);
                    smallBinary[i] &= ~(1L << bit);
                    continue;
                }

                int j = i;
                int b = bit;

                while ((largeBinary[j] & (1L << b)) != 0) { // search for next bit to add
                    largeBinary[j] &= ~(1L << b);

                    b++;
                    if (b >= 64) { // switch to next array if at the end of current
                        b = 0;
                        j++;
                        if (j >= largeBinary.length) { // add more binaries if no more space
                            largeBinary = Arrays.copyOf(largeBinary, largeBinary.length + 1);
                        }
                    }
                }

                smallBinary[i] &= ~(1L << bit);
                largeBinary[j] |= (1L << b);
            }
        }

        this.binary = largeBinary;

        return this;
    }

    public BigNumber optimizedSub(BigNumber subtractor) { // TODO: make it actually subtract
        if (subtractor.isZero()) { // return this if subtractor is zero
            return this;
        }

        if (this.isZero()) { // return the other number negated if this is zero
            this.binary = subtractor.binary;
            this.BCD = subtractor.BCD;
            this.negative = !subtractor.isNegative();
            return this;
        }

        if (this.isNegative() == subtractor.isNegative()) { // if signs are the same use optimizedAdd
            return this.optimizedAdd(subtractor);
        }

        BigNumber smallest = this.isAbsolutelyLesserThan(subtractor) ? this : subtractor;
        BigNumber largest = this.isAbsolutelyLesserThan(subtractor) ? subtractor : this;

        long[] smallBinary = Arrays.copyOf(smallest.binary, smallest.binary.length);
        long[] largeBinary = Arrays.copyOf(largest.binary, largest.binary.length);

        for (int i = 0; i < smallBinary.length; i++) {
            for (int bit = 0; bit < 64; bit++) {
                if (smallBinary[i] == 0) { // skip rest of the binary
                    break;
                }

                if ((smallBinary[i] & (1L << bit)) == 0) { // continue to next bit if 0
                    continue;
                }

                if ((largeBinary[i] & (1L << bit)) != 0) { // subtract bit if present in largest
                    largeBinary[i] &= ~(1L << bit);
                    smallBinary[i] &= ~(1L << bit);
                    continue;
                }

                int j = i;
                int b = bit;

                while ((largeBinary[j] & (1L << b)) == 0) { // search for next set bit to remove
                    largeBinary[j] |= (1L << b); // set bit

                    b++;
                    if (b >= 64) { // switch to next array if at the end of current
                        b = 0;
                        j++;
                    }
                }

                smallBinary[i] &= ~(1L << bit); // unset bit
                largeBinary[j] &= ~(1L << b); // unset bit
            }
        }

        this.binary = largeBinary;
        this.negative = largest.negative;

        return this;
    }

    //#endregion

    //#region multiply

    public BigNumber multiplyBy2() {
        boolean remainder = false;
        for(int i = 0; i < this.binary.length; i++) {
            if ((binary[i] & (1L << 63)) == 0) {
                binary[i] <<= 1;
                if(remainder) binary[i] |= 1L;
                remainder = false;
                continue;
            }

            if (i == binary.length - 1) {
                binary = Arrays.copyOf(binary, binary.length + 1);
                binary[i] <<= 1;
                if(remainder) binary[i] |= 1L;
                binary[i+1] = 1;
                return this;
            }

            binary[i] <<= 1;
            if (remainder) {
                binary[i] |= 1L;
            }
            remainder = true;
        }
        return this;
    }

    //#endregion

    //#endregion
}
