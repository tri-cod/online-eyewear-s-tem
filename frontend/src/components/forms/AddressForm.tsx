import { useForm } from 'react-hook-form';
import type { Address } from '../../types/shared';

export type AddressFormData = {
  receiverName: string;
  receiverPhone: string;
  province: string;
  district: string;
  ward: string;
  detailAddress: string;
  isDefault: boolean;
};

interface AddressFormProps {
  initialValues?: Address;
  onSubmit: (data: AddressFormData) => void | Promise<void>;
  submitLabel?: string;
}

export default function AddressForm({ initialValues, onSubmit, submitLabel = 'Save address' }: AddressFormProps) {
  const { register, handleSubmit } = useForm<AddressFormData>({
    defaultValues: initialValues
      ? {
          receiverName: initialValues.receiverName,
          receiverPhone: initialValues.receiverPhone,
          province: initialValues.province,
          district: initialValues.district,
          ward: initialValues.ward,
          detailAddress: initialValues.detailAddress,
          isDefault: initialValues.isDefault,
        }
      : {
          receiverName: '',
          receiverPhone: '',
          province: '',
          district: '',
          ward: '',
          detailAddress: '',
          isDefault: false,
        },
  });

  return (
    <form onSubmit={handleSubmit(onSubmit)} style={{ display: 'grid', gap: 8 }}>
      <input className="input" placeholder="Receiver name" {...register('receiverName')} />
      <input className="input" placeholder="Receiver phone" {...register('receiverPhone')} />
      <input className="input" placeholder="Province" {...register('province')} />
      <input className="input" placeholder="District" {...register('district')} />
      <input className="input" placeholder="Ward" {...register('ward')} />
      <input className="input" placeholder="Detail address" {...register('detailAddress')} />
      <label>
        <input type="checkbox" {...register('isDefault')} /> Set as default
      </label>
      <button className="btn btn-primary" type="submit">
        {submitLabel}
      </button>
    </form>
  );
}
