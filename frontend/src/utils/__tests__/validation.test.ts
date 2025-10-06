import { 
  validateEmail, 
  validatePassword, 
  validateRequired, 
  validateForm,
  validationRules 
} from '../validation';

describe('Validation Utils', () => {
  describe('validateEmail', () => {
    it('should validate correct email formats', () => {
      expect(validateEmail('test@example.com')).toBe(true);
      expect(validateEmail('user.name@domain.co.uk')).toBe(true);
      expect(validateEmail('test+tag@example.org')).toBe(true);
      expect(validateEmail('123@numbers.com')).toBe(true);
    });

    it('should reject invalid email formats', () => {
      expect(validateEmail('')).toBe(false);
      expect(validateEmail('invalid')).toBe(false);
      expect(validateEmail('@example.com')).toBe(false);
      expect(validateEmail('test@')).toBe(false);
      expect(validateEmail('test.example.com')).toBe(false);
      expect(validateEmail('test@.com')).toBe(false);
      expect(validateEmail('test@com.')).toBe(false);
    });

    it('should handle edge cases', () => {
      expect(validateEmail(null as any)).toBe(false);
      expect(validateEmail(undefined as any)).toBe(false);
      expect(validateEmail(123 as any)).toBe(false);
    });
  });

  describe('validatePassword', () => {
    it('should validate strong passwords', () => {
      expect(validatePassword('Password123!')).toBe(true);
      expect(validatePassword('MyStr0ng#Pass')).toBe(true);
      expect(validatePassword('Complex@Pass1')).toBe(true);
    });

    it('should reject weak passwords', () => {
      expect(validatePassword('')).toBe(false);
      expect(validatePassword('123')).toBe(false); // Too short
      expect(validatePassword('password')).toBe(false); // No uppercase, numbers, or special chars
      expect(validatePassword('PASSWORD')).toBe(false); // No lowercase, numbers, or special chars
      expect(validatePassword('Password')).toBe(false); // No numbers or special chars
      expect(validatePassword('Password123')).toBe(false); // No special chars
      expect(validatePassword('P@ssword')).toBe(false); // No numbers
      expect(validatePassword('password123!')).toBe(false); // No uppercase
    });

    it('should handle edge cases', () => {
      expect(validatePassword(null as any)).toBe(false);
      expect(validatePassword(undefined as any)).toBe(false);
      expect(validatePassword(123 as any)).toBe(false);
    });
  });

  describe('validateRequired', () => {
    it('should validate non-empty strings', () => {
      expect(validateRequired('test')).toBe(true);
      expect(validateRequired('hello world')).toBe(true);
      expect(validateRequired('123')).toBe(true);
    });

    it('should reject empty or whitespace-only strings', () => {
      expect(validateRequired('')).toBe(false);
      expect(validateRequired('   ')).toBe(false);
      expect(validateRequired('\t\n')).toBe(false);
    });

    it('should handle edge cases', () => {
      expect(validateRequired(null as any)).toBe(false);
      expect(validateRequired(undefined as any)).toBe(false);
      expect(validateRequired(0 as any)).toBe(false);
      expect(validateRequired(false as any)).toBe(false);
    });
  });

  describe('validateForm', () => {
    it('should validate complete registration form', () => {
      const validForm = {
        username: 'testuser',
        email: 'test@example.com',
        password: 'Password123!',
        firstName: 'Test',
        lastName: 'User',
        phone: '1234567890',
        address: '123 Test St',
      };

      const rules = {
        username: validationRules.username,
        email: validationRules.email,
        password: validationRules.password,
        firstName: validationRules.firstName,
        lastName: validationRules.lastName,
        phone: validationRules.phone,
      };

      const result = validateForm(validForm, rules);
      expect(result.isValid).toBe(true);
      expect(result.errors).toEqual({});
    });

    it('should validate complete login form', () => {
      const validForm = {
        username: 'testuser',
        password: 'Password123!',
      };

      const rules = {
        username: validationRules.username,
        password: validationRules.password,
      };

      const result = validateForm(validForm, rules);
      expect(result.isValid).toBe(true);
      expect(result.errors).toEqual({});
    });

    it('should return errors for invalid form data', () => {
      const invalidForm = {
        username: '',
        email: 'invalid-email',
        password: 'weak',
        firstName: '',
        lastName: 'User',
      };

      const rules = {
        username: validationRules.username,
        email: validationRules.email,
        password: validationRules.password,
        firstName: validationRules.firstName,
        lastName: validationRules.lastName,
      };

      const result = validateForm(invalidForm, rules);
      expect(result.isValid).toBe(false);
      expect(result.errors).toHaveProperty('username');
      expect(result.errors).toHaveProperty('email');
      expect(result.errors).toHaveProperty('password');
      expect(result.errors).toHaveProperty('firstName');
      expect(result.errors).not.toHaveProperty('lastName');
    });

    it('should validate required fields based on form type', () => {
      const loginForm = {
        username: 'testuser',
        password: 'Password123!',
      };

      const rules = {
        username: validationRules.username,
        password: validationRules.password,
      };

      const result = validateForm(loginForm, rules);
      expect(result.isValid).toBe(true);
      expect(result.errors).toEqual({});
    });

    it('should handle missing optional fields gracefully', () => {
      const minimalForm = {
        username: 'testuser',
        email: 'test@example.com',
        password: 'Password123!',
        firstName: 'Test',
        lastName: 'User',
        // phone and address are optional
      };

      const rules = {
        username: validationRules.username,
        email: validationRules.email,
        password: validationRules.password,
        firstName: validationRules.firstName,
        lastName: validationRules.lastName,
      };

      const result = validateForm(minimalForm, rules);
      expect(result.isValid).toBe(true);
      expect(result.errors).toEqual({});
    });

    it('should validate phone number format', () => {
      const formWithPhone = {
        username: 'testuser',
        email: 'test@example.com',
        password: 'Password123!',
        firstName: 'Test',
        lastName: 'User',
        phone: '1234567890',
      };

      const rules = {
        username: validationRules.username,
        email: validationRules.email,
        password: validationRules.password,
        firstName: validationRules.firstName,
        lastName: validationRules.lastName,
        phone: validationRules.phone,
      };

      const result = validateForm(formWithPhone, rules);
      expect(result.isValid).toBe(true);
      expect(result.errors).toEqual({});
    });

    it('should reject invalid phone number format', () => {
      const formWithInvalidPhone = {
        username: 'testuser',
        email: 'test@example.com',
        password: 'Password123!',
        firstName: 'Test',
        lastName: 'User',
        phone: 'invalid-phone',
      };

      const rules = {
        username: validationRules.username,
        email: validationRules.email,
        password: validationRules.password,
        firstName: validationRules.firstName,
        lastName: validationRules.lastName,
        phone: validationRules.phone,
      };

      const result = validateForm(formWithInvalidPhone, rules);
      expect(result.isValid).toBe(false);
      expect(result.errors).toHaveProperty('phone');
    });
  });
});
