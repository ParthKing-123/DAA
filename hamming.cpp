#include <iostream>
#include <vector>
using namespace std;

// Sender side: Generate Hamming Code
vector<int> generator(vector<int> data) {
    vector<int> hamming(7);

    // Positions: 1 2 3 4 5 6 7
    //            P1 P2 D1 P4 D2 D3 D4

    hamming[2] = data[0];
    hamming[4] = data[1];
    hamming[5] = data[2];
    hamming[6] = data[3];

    // Calculate parity bits
    hamming[0] = hamming[2] ^ hamming[4] ^ hamming[6]; // P1
    hamming[1] = hamming[2] ^ hamming[5] ^ hamming[6]; // P2
    hamming[3] = hamming[4] ^ hamming[5] ^ hamming[6]; // P4

    return hamming;
}


// Receiver side: Detect Hamming Code Error
void checker(vector<int> hamming) {

    int p1 = hamming[0] ^ hamming[2] ^ hamming[4] ^ hamming[6];
    int p2 = hamming[1] ^ hamming[2] ^ hamming[5] ^ hamming[6];
    int p4 = hamming[3] ^ hamming[4] ^ hamming[5] ^ hamming[6];

    // Calculate error position
    int errorPosition = p4 * 4 + p2 * 2 + p1;

    if (errorPosition == 0) {
        cout << "No error detected." << endl;
    }
    else {
        cout << "Error detected at position: "
             << errorPosition << endl;
    }
}


int main() {

    string input;
    vector<int> data(4);

    cout << "Enter 4-bit data: ";
    cin >> input;

    for (int i = 0; i < 4; i++) {
        data[i] = input[i] - '0';
    }

    // -------- SENDER --------
    vector<int> hamming = generator(data);

    cout << "\nGenerated Hamming Code: ";

    for (int bit : hamming) {
        cout << bit;
    }

    cout << endl;

    // -------- TRANSMISSION --------
    int errorPosition;

    cout << "\nEnter position to introduce error (1-7, 0 for no error): ";
    cin >> errorPosition;

    if (errorPosition >= 1 && errorPosition <= 7) {
        hamming[errorPosition - 1] ^= 1;
    }

    cout << "Received Code: ";

    for (int bit : hamming) {
        cout << bit;
    }

    cout << endl;

    // -------- RECEIVER --------
    checker(hamming);

    return 0;
}