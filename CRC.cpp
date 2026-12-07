
#include <iostream>
#include <string>
#include <vector>
using namespace std;

// Perform modulo-2 division and return CRC remainder
string divideCRC(string data, const string& generator) {
    int n = generator.length();

    for (int i = 0; i <= (int)data.length() - n; i++) {
        if (data[i] == '1') {
            for (int j = 0; j < n; j++) {
                data[i + j] =
                    (data[i + j] == generator[j]) ? '0' : '1';
            }
        }
    }

    return data.substr(data.length() - n + 1);
}

bool validBits(const string& s) {
    if (s.empty()) return false;

    for (char c : s) {
        if (c != '0' && c != '1')
            return false;
    }

    return true;
}

bool noError(const string& data, const string& generator) {
    string remainder = divideCRC(data, generator);
    return remainder.find('1') == string::npos;
}

int main() {
    string data, generator, received;

    cout << "Enter data bits: ";
    cin >> data;

    cout << "Enter generator polynomial bits: ";
    cin >> generator;

    if (!validBits(data) || !validBits(generator) ||
        generator.length() < 2 || generator[0] != '1' ||
        generator.back() != '1') {
        cout << "Invalid data or generator polynomial!\n";
        return 1;
    }

    // Sender side
    string appended =
        data + string(generator.length() - 1, '0');

    string remainder = divideCRC(appended, generator);
    string transmitted = data + remainder;

    cout << "\nCRC remainder: " << remainder;
    cout << "\nTransmitted data: " << transmitted;

    // Receiver side
    cout << "\nEnter received data: ";
    cin >> received;

    if (!validBits(received) ||
        received.length() != transmitted.length()) {
        cout << "Invalid received data or frame length!\n";
        return 1;
    }

    cout << "\nReceived data: " << received;

    if (noError(received, generator)) {
        cout << "\nNo error detected.";
        cout << "\nReceived data is already valid.\n";
        return 0;
    }

    cout << "\nError detected! Searching for faulty bit...\n";

    vector<int> candidates;

    // Try flipping each bit, one at a time
    for (int i = 0; i < (int)received.length(); i++) {
        string test = received;

        // Flip bit: 0 -> 1 or 1 -> 0
        test[i] = (test[i] == '0') ? '1' : '0';

        if (noError(test, generator)) {
            candidates.push_back(i);
        }
    }

    if (candidates.size() == 1) {
        int pos = candidates[0];
        string corrected = received;

        corrected[pos] =
            (corrected[pos] == '0') ? '1' : '0';

        cout << "\nFaulty bit position (from left): "
             << pos + 1;

        cout << "\nCorrected data: " << corrected;
        cout << "\nError corrected successfully!\n";
    }
    else if (candidates.empty()) {
        cout << "\nCould not correct the error.";
        cout << "\nIt may involve multiple bit errors.\n";
    }
    else {
        cout << "\nError detected, but the faulty bit is ambiguous.";
        cout << "\nPossible faulty bit positions (from left): ";

        for (int pos : candidates)
            cout << pos + 1 << " ";

        cout << "\nCannot safely determine which bit is faulty.\n";
    }

    return 0;
}
