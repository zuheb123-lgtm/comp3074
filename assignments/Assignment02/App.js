import 'react-native-gesture-handler';
import React, { useState } from 'react';
import {
  StyleSheet,
  Text,
  TextInput,
  Pressable,
  ScrollView,
  View,
} from 'react-native';
import { NavigationContainer } from '@react-navigation/native';
import { createDrawerNavigator } from '@react-navigation/drawer';

// makes the drawer (the side menu)
const Drawer = createDrawerNavigator();

// main screen with the pay calculator
function MainScreen() {
  // what the user types in
  const [hours, setHours] = useState('');
  const [rate, setRate] = useState('');
  const [taxRate, setTaxRate] = useState('');

  // the results and error message
  const [pay, setPay] = useState(null);
  const [overtimePay, setOvertimePay] = useState(null);
  const [totalPay, setTotalPay] = useState(null);
  const [tax, setTax] = useState(null);
  const [error, setError] = useState('');

  // runs when calculate is pressed
  const calculate = () => {
    // turn the text into numbers
    const h = parseFloat(hours);
    const r = parseFloat(rate);
    const t = parseFloat(taxRate);

    // if any field is empty or not a number, show an error and stop
    if (isNaN(h) || isNaN(r) || isNaN(t)) {
      setError('Please enter valid numbers in all fields');
      setPay(null);
      return;
    }
    setError('');

    // regular pay and overtime
    let p;
    let o;
    if (h <= 40) {
      p = h * r;
      o = 0;
    } else {
      p = 40 * r;
      o = (h - 40) * r * 1.5;
    }

    // save the results so they show on screen
    setPay(p);
    setOvertimePay(o);
    setTotalPay(p + o);
    setTax(p * t);
  };

  return (
    <ScrollView contentContainerStyle={styles.container}>
      {/* inputs */}
      <TextInput
        style={styles.input}
        placeholder="Number of hours worked"
        keyboardType="decimal-pad"
        value={hours}
        onChangeText={setHours}
      />
      <TextInput
        style={styles.input}
        placeholder="Hourly rate"
        keyboardType="decimal-pad"
        value={rate}
        onChangeText={setRate}
      />
      <TextInput
        style={styles.input}
        placeholder="Tax rate (e.g. 0.13 for 13%)"
        keyboardType="decimal-pad"
        value={taxRate}
        onChangeText={setTaxRate}
      />

      <Pressable style={styles.button} onPress={calculate}>
        <Text style={styles.buttonText}>Calculate</Text>
      </Pressable>

      {/* error message if the input is bad */}
      {error !== '' && <Text style={styles.error}>{error}</Text>}

      {/* results only show after a good calculation */}
      {pay !== null && (
        <>
          <Text style={styles.result}>Pay: ${pay.toFixed(2)}</Text>
          <Text style={styles.result}>Overtime Pay: ${overtimePay.toFixed(2)}</Text>
          <Text style={styles.result}>Total Pay: ${totalPay.toFixed(2)}</Text>
          <Text style={styles.result}>Tax: ${tax.toFixed(2)}</Text>
        </>
      )}
    </ScrollView>
  );
}

// about screen with my name and student id
function AboutScreen() {
  return (
    <View style={styles.aboutContainer}>
      <Text style={styles.aboutText}>Name: Zuheb Mohamud</Text>
      <Text style={styles.aboutText}>Student ID: 101555019</Text>
    </View>
  );
}

// the drawer has the main and about screens in it
export default function App() {
  return (
    <NavigationContainer>
      <Drawer.Navigator initialRouteName="Main">
        <Drawer.Screen name="Main" component={MainScreen} />
        <Drawer.Screen name="About" component={AboutScreen} />
      </Drawer.Navigator>
    </NavigationContainer>
  );
}

// styles
const styles = StyleSheet.create({
  container: {
    padding: 20,
  },
  input: {
    borderWidth: 1,
    borderColor: '#999',
    borderRadius: 8,
    padding: 12,
    marginBottom: 12,
    fontSize: 16,
  },
  button: {
    backgroundColor: '#1D4ED8',
    padding: 14,
    borderRadius: 8,
    alignItems: 'center',
    marginTop: 8,
  },
  buttonText: {
    color: 'white',
    fontWeight: 'bold',
    fontSize: 16,
  },
  error: {
    color: '#B00020',
    marginTop: 16,
    fontSize: 16,
  },
  result: {
    fontSize: 18,
    marginTop: 12,
  },
  aboutContainer: {
    flex: 1,
    justifyContent: 'center',
    alignItems: 'center',
  },
  aboutText: {
    fontSize: 22,
    marginTop: 10,
  },
});