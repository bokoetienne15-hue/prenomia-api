import { Stack } from 'expo-router';
import { StatusBar } from 'expo-status-bar';
import { SafeAreaProvider } from 'react-native-safe-area-context';

export default function RootLayout() {
  return <SafeAreaProvider><StatusBar style="light" backgroundColor="#050505" /><Stack screenOptions={{ headerShown: false, contentStyle: { backgroundColor: '#050505' } }} /></SafeAreaProvider>;
}
