#include <iostream>
#include <vector>
#include <cmath>


using namespace std;


// Function to print a bit vector
void printVector(const vector<int>& vec) {
    for (int bit : vec) {
        cout << bit << " ";
    }
    cout << endl;
}


// SENDER SIDE: Encodes 4-bit message into 7-bit Hamming Code
vector<int> encodeHamming74(const vector<int>& msg) {
    // 7-bit codeword array initialized to 0
    // Indexing: 1-based (positions 1 through 7)
    vector<int> code(8, 0);


    // Place data bits at non-power-of-2 positions: 3, 5, 6, 7
    code[3] = msg[0]; // D1
    code[5] = msg[1]; // D2
    code[6] = msg[2]; // D3
    code[7] = msg[3]; // D4


    // Calculate parity bits using Even Parity scheme
    // P1 (pos 1): checks positions 1, 3, 5, 7
    code[1] = code[3] ^ code[5] ^ code[7];


    // P2 (pos 2): checks positions 2, 3, 6, 7
    code[2] = code[3] ^ code[6] ^ code[7];


    // P4 (pos 4): checks positions 4, 5, 6, 7
    code[4] = code[5] ^ code[6] ^ code[7];


    // Return the 7-bit codeword (indices 1 to 7)
    return vector<int>(code.begin() + 1, code.end());
}


// RECEIVER SIDE: Detects, corrects error, and extracts 4-bit message
void decodeHamming74(vector<int> received) {
    // Convert to 1-based indexing for calculation
    vector<int> code(8, 0);
    for (int i = 0; i < 7; ++i) {
        code[i + 1] = received[i];
    }


    // Calculate syndrome bits (S1, S2, S4)
    int s1 = code[1] ^ code[3] ^ code[5] ^ code[7];
    int s2 = code[2] ^ code[3] ^ code[6] ^ code[7];
    int s4 = code[4] ^ code[5] ^ code[6] ^ code[7];


    // Decimal value of syndrome gives the 1-based error position
    int errorPos = s1 * 1 + s2 * 2 + s4 * 4;


    cout << "\n--- RECEIVER SIDE ANALYSIS ---" << endl;
    if (errorPos == 0) {
        cout << "Status: No error detected in transmission." << endl;
    } else {
        cout << "Status: Error detected at Bit Position " << errorPos << "!" << endl;
        cout << "Correcting error..." << endl;
        
        // Flip the corrupted bit to correct it
        code[errorPos] ^= 1;
        
        cout << "Corrected 7-bit Codeword: ";
        for (int i = 1; i <= 7; ++i) cout << code[i] << " ";
        cout << endl;
    }


    // Extract original 4 data bits (Positions: 3, 5, 6, 7)
    vector<int> extractedMsg = { code[3], code[5], code[6], code[7] };
    cout << "Extracted 4-bit Message  : ";
    printVector(extractedMsg);
}


int main() {
    vector<int> message(4);


    cout << "==========================================" << endl;
    cout << "     HAMMING CODE (7,4) SIMULATION        " << endl;
    cout << "==========================================" << endl;


    // 1. Sender Input
    cout << "\n[SENDER] Enter 4-bit message (0 or 1 separated by spaces): ";
    for (int i = 0; i < 4; ++i) {
        cin >> message[i];
    }


    // Encode
    vector<int> transmitted = encodeHamming74(message);
    cout << "Transmitted 7-bit Codeword: ";
    printVector(transmitted);


    // 2. Channel / Receiver Side Simulation
    cout << "\n[CHANNEL] Enter received 7-bit codeword (simulate single-bit error if desired): ";
    vector<int> received(7);
    for (int i = 0; i < 7; ++i) {
        cin >> received[i];
    }


    // Decode & Correct
    decodeHamming74(received);


    return 0;
}
